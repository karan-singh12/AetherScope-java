package com.observability.backend.controller;

import com.observability.backend.dto.ApiResponse;
import com.observability.backend.dto.IngestLogRequest;
import com.observability.backend.entity.InferenceLog;
import com.observability.backend.repository.InferenceLogRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
public class LogsController {

    private final InferenceLogRepository inferenceLogRepository;

    public LogsController(InferenceLogRepository inferenceLogRepository) {
        this.inferenceLogRepository = inferenceLogRepository;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> ingestLog(@Valid @RequestBody IngestLogRequest body) {
        InferenceLog log = new InferenceLog();
        log.setConversationId(body.getConversationId());
        log.setProvider(body.getProvider());
        log.setModel(body.getModel());
        log.setLatency(body.getLatency());
        log.setPromptTokens(body.getPromptTokens());
        log.setCompletionTokens(body.getCompletionTokens());
        log.setTotalTokens(body.getTotalTokens());
        log.setStatus(body.getStatus());
        log.setInputPreview(body.getInputPreview());
        log.setOutputPreview(body.getOutputPreview());
        log.setErrorMessage(body.getErrorMessage());

        inferenceLogRepository.save(log);

        return ApiResponse.success("Log ingested", null);
    }
}
