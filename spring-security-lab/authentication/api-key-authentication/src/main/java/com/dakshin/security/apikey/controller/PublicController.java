package com.dakshin.security.apikey.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Public endpoints — accessible without an API key.
 * Useful for health checks, service info, or onboarding documentation.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "api-key-authentication",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "Dakshin API Key Authentication Lab",
                "version", "1.0.0",
                "description", "Spring Security API Key Authentication demo — no key required for this endpoint.",
                "documentation", Map.of(
                        "auth_header", "X-API-KEY",
                        "public_endpoints", "/api/public/**",
                        "protected_endpoints", "/api/**",
                        "admin_endpoints", "/api/admin/**",
                        "analytics_endpoints", "/api/analytics/**"
                )
        ));
    }
}
