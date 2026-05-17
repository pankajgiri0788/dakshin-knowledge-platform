package com.dakshin.security.apikey.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints — requires ROLE_ADMIN.
 * Demonstrates both URL-based and method-level security.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(Map.of(
                "dashboard", "Admin Dashboard",
                "stats", Map.of(
                        "totalApiKeys", 3,
                        "activeUsers", 42,
                        "requestsToday", 1_287
                ),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/keys")
    public ResponseEntity<Map<String, Object>> registeredKeys() {
        return ResponseEntity.ok(Map.of(
                "keys", List.of(
                        Map.of("name", "admin-service", "roles", "ADMIN,USER", "status", "ACTIVE"),
                        Map.of("name", "read-only-client", "roles", "USER", "status", "ACTIVE"),
                        Map.of("name", "analytics-service", "roles", "ANALYTICS,USER", "status", "ACTIVE")
                ),
                "total", 3,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Example of method-level security using @PreAuthorize.
     * Even though URL-level config already requires ADMIN for /api/admin/**,
     * this demonstrates defense-in-depth.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> settings() {
        return ResponseEntity.ok(Map.of(
                "settings", Map.of(
                        "keyRotationDays", 90,
                        "maxKeysPerService", 5,
                        "rateLimitPerMinute", 100,
                        "auditLoggingEnabled", true
                ),
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
