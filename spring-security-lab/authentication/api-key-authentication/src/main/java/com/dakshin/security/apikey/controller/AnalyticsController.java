package com.dakshin.security.apikey.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Analytics endpoints — requires ROLE_ANALYTICS.
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> metrics() {
        return ResponseEntity.ok(Map.of(
                "metrics", Map.of(
                        "p99Latency", "45ms",
                        "p50Latency", "12ms",
                        "errorRate", "0.02%",
                        "throughput", "3,200 req/min"
                ),
                "period", "last_24_hours",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/reports")
    public ResponseEntity<Map<String, Object>> reports() {
        return ResponseEntity.ok(Map.of(
                "reports", List.of(
                        Map.of("id", "RPT-001", "title", "Weekly API Usage", "status", "READY"),
                        Map.of("id", "RPT-002", "title", "Error Rate Trend", "status", "PROCESSING"),
                        Map.of("id", "RPT-003", "title", "Top Consumers", "status", "READY")
                ),
                "total", 3,
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
