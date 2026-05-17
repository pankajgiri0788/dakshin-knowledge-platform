package com.dakshin.security.apikey.controller;

import com.dakshin.security.apikey.security.ApiKeyAuthenticationToken;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Protected endpoints — accessible to any authenticated API key holder (any role).
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> profile(Authentication authentication) {
        ApiKeyAuthenticationToken token = (ApiKeyAuthenticationToken) authentication;

        List<String> authorities = token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(Map.of(
                "keyName", token.getPrincipal(),
                "authorities", authorities,
                "timestamp", LocalDateTime.now().toString(),
                "message", "You are authenticated with a valid API key."
        ));
    }

    @GetMapping("/resources")
    public ResponseEntity<Map<String, Object>> resources() {
        return ResponseEntity.ok(Map.of(
                "resources", List.of(
                        Map.of("id", 1, "name", "Spring Security Fundamentals", "type", "DOCUMENT"),
                        Map.of("id", 2, "name", "API Key Best Practices", "type", "GUIDE"),
                        Map.of("id", 3, "name", "OAuth2 vs API Keys", "type", "ARTICLE")
                ),
                "total", 3,
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
