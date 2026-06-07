package com.observability.backend.repository;

import com.observability.backend.entity.InferenceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface InferenceLogRepository extends JpaRepository<InferenceLog, String> {

    long countByStatus(String status);

    @Query("SELECT SUM(l.totalTokens) FROM InferenceLog l")
    Long sumTotalTokens();

    @Query("SELECT AVG(l.latency) FROM InferenceLog l")
    Double averageLatency();

    @Query(value = "SELECT to_char(timestamp\\:\\:date, 'YYYY-MM-DD') as day, COUNT(*) as count " +
                   "FROM \"InferenceLog\" " +
                   "GROUP BY day " +
                   "ORDER BY day DESC " +
                   "LIMIT 30", nativeQuery = true)
    List<Object[]> findDailyRequestsNative();

    @Query("SELECT l.provider as provider, SUM(l.totalTokens) as totalTokens, COUNT(l) as requests " +
           "FROM InferenceLog l " +
           "GROUP BY l.provider")
    List<Map<String, Object>> findProviderUsage();

    @Query(value = "SELECT to_char(timestamp\\:\\:date, 'YYYY-MM-DD') as day, ROUND(AVG(latency)) as avg_latency " +
                   "FROM \"InferenceLog\" " +
                   "GROUP BY day " +
                   "ORDER BY day DESC " +
                   "LIMIT 30", nativeQuery = true)
    List<Object[]> findLatencyTrendsNative();

    List<InferenceLog> findTop100ByOrderByTimestampDesc();
}
