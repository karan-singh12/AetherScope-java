package com.observability.backend.controller;

import com.observability.backend.dto.ApiResponse;
import com.observability.backend.entity.InferenceLog;
import com.observability.backend.repository.InferenceLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final InferenceLogRepository inferenceLogRepository;

    public DashboardController(InferenceLogRepository inferenceLogRepository) {
        this.inferenceLogRepository = inferenceLogRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary() {
        long totalRequests = inferenceLogRepository.count();
        
        Long totalTokensVal = inferenceLogRepository.sumTotalTokens();
        long totalTokens = totalTokensVal != null ? totalTokensVal : 0;
        
        Double avgLatencyVal = inferenceLogRepository.averageLatency();
        int averageLatency = avgLatencyVal != null ? (int) Math.round(avgLatencyVal) : 0;
        
        long errors = inferenceLogRepository.countByStatus("error");
        double errorRate = totalRequests == 0 ? 0.0 : (double) errors / totalRequests;

        Map<String, Object> data = new HashMap<>();
        data.put("totalRequests", totalRequests);
        data.put("totalTokens", totalTokens);
        data.put("averageLatency", averageLatency);
        data.put("errorRate", errorRate);

        return ApiResponse.success("Dashboard summary", data);
    }

    @GetMapping("/daily-requests")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> dailyRequests() {
        List<Object[]> rows = inferenceLogRepository.findDailyRequestsNative();
        List<Map<String, Object>> serializedRows = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("day", row[0]);
            map.put("count", row[1] != null ? ((Number) row[1]).intValue() : 0);
            serializedRows.add(map);
        }

        return ApiResponse.success("Daily requests", serializedRows);
    }

    @GetMapping("/provider-usage")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> providerUsage() {
        List<Map<String, Object>> dbRows = inferenceLogRepository.findProviderUsage();
        List<Map<String, Object>> data = new ArrayList<>();

        for (Map<String, Object> row : dbRows) {
            Map<String, Object> map = new HashMap<>();
            map.put("provider", row.get("provider"));
            map.put("totalTokens", row.get("totalTokens") != null ? ((Number) row.get("totalTokens")).longValue() : 0L);
            map.put("requests", row.get("requests") != null ? ((Number) row.get("requests")).longValue() : 0L);
            data.add(map);
        }

        return ApiResponse.success("Provider usage", data);
    }

    @GetMapping("/latency-trends")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> latencyTrends() {
        List<Object[]> rows = inferenceLogRepository.findLatencyTrendsNative();
        List<Map<String, Object>> serializedRows = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("day", row[0]);
            map.put("avg_latency", row[1] != null ? ((Number) row[1]).intValue() : 0);
            serializedRows.add(map);
        }

        return ApiResponse.success("Latency trends", serializedRows);
    }

    @GetMapping("/anomalies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> anomalies() {
        List<InferenceLog> logs = inferenceLogRepository.findTop100ByOrderByTimestampDesc();
        List<Map<String, Object>> anomaliesList = new ArrayList<>();

        for (InferenceLog log : logs) {
            if ("error".equals(log.getStatus())) {
                Map<String, Object> anomaly = new HashMap<>();
                anomaly.put("id", log.getId() + "-error");
                anomaly.put("logId", log.getId());
                anomaly.put("type", "error");
                anomaly.put("severity", "critical");
                anomaly.put("message", "Request failed on model " + log.getModel() + " (" + log.getProvider() + ")");
                anomaly.put("timestamp", log.getTimestamp());
                anomaly.put("details", log.getErrorMessage() != null ? log.getErrorMessage() : "Unknown provider error");
                anomaly.put("latency", log.getLatency());
                anomaly.put("tokens", log.getTotalTokens());
                anomaly.put("model", log.getModel());
                anomaly.put("provider", log.getProvider());
                anomaliesList.add(anomaly);
            }

            if (log.getLatency() != null && log.getLatency() > 3000) {
                Map<String, Object> anomaly = new HashMap<>();
                anomaly.put("id", log.getId() + "-latency");
                anomaly.put("logId", log.getId());
                anomaly.put("type", "latency");
                anomaly.put("severity", log.getLatency() > 8000 ? "critical" : "high");
                anomaly.put("message", "Unusually high latency detected: " + log.getLatency() + "ms");
                anomaly.put("timestamp", log.getTimestamp());
                anomaly.put("details", "Model " + log.getModel() + " responded in " + log.getLatency() + "ms (threshold is 3000ms).");
                anomaly.put("latency", log.getLatency());
                anomaly.put("tokens", log.getTotalTokens());
                anomaly.put("model", log.getModel());
                anomaly.put("provider", log.getProvider());
                anomaliesList.add(anomaly);
            }

            if (log.getTotalTokens() != null && log.getTotalTokens() > 3500) {
                Map<String, Object> anomaly = new HashMap<>();
                anomaly.put("id", log.getId() + "-tokens");
                anomaly.put("logId", log.getId());
                anomaly.put("type", "token_usage");
                anomaly.put("severity", log.getTotalTokens() > 6000 ? "high" : "medium");
                anomaly.put("message", "Excessive token usage: " + log.getTotalTokens() + " tokens");
                anomaly.put("timestamp", log.getTimestamp());
                anomaly.put("details", "Model " + log.getModel() + " consumed " + log.getTotalTokens() + " tokens (threshold is 3500).");
                anomaly.put("latency", log.getLatency());
                anomaly.put("tokens", log.getTotalTokens());
                anomaly.put("model", log.getModel());
                anomaly.put("provider", log.getProvider());
                anomaliesList.add(anomaly);
            }
        }

        int criticalCount = 0;
        int highCount = 0;
        int mediumCount = 0;

        for (Map<String, Object> anomaly : anomaliesList) {
            String severity = (String) anomaly.get("severity");
            if ("critical".equals(severity)) {
                criticalCount++;
            } else if ("high".equals(severity)) {
                highCount++;
            } else if ("medium".equals(severity)) {
                mediumCount++;
            }
        }

        int totalDeduction = (criticalCount * 15) + (highCount * 8) + (mediumCount * 3);
        int healthScore = Math.max(0, 100 - totalDeduction);

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", anomaliesList.size());
        summary.put("critical", criticalCount);
        summary.put("high", highCount);
        summary.put("medium", mediumCount);
        summary.put("healthScore", healthScore);

        Map<String, Object> data = new HashMap<>();
        data.put("anomalies", anomaliesList);
        data.put("summary", summary);

        return ApiResponse.success("Dashboard anomalies", data);
    }
}
