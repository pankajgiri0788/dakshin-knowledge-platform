package com.dakshin.security.apikey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests verifying the API Key authentication flow end-to-end.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiKeyAuthenticationApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String ADMIN_KEY = "dakshin-admin-api-key-2026-xK9mP2vL";
    private static final String READONLY_KEY = "dakshin-readonly-api-key-2026-qR7nT4wJ";
    private static final String ANALYTICS_KEY = "dakshin-analytics-api-key-2026-hY3bN8cF";
    private static final String INVALID_KEY = "this-key-does-not-exist";

    // ──────────────────────────────────────────────────
    // Public Endpoints
    // ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Public Endpoints")
    class PublicEndpoints {

        @Test
        @DisplayName("GET /api/public/health — should return 200 without API key")
        void healthEndpointIsPublic() throws Exception {
            mockMvc.perform(get("/api/public/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        @DisplayName("GET /api/public/info — should return 200 without API key")
        void infoEndpointIsPublic() throws Exception {
            mockMvc.perform(get("/api/public/info"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.service").exists());
        }
    }

    // ──────────────────────────────────────────────────
    // Authentication — Missing / Invalid Key
    // ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Authentication — Missing / Invalid Key")
    class AuthenticationFailures {

        @Test
        @DisplayName("GET /api/user/profile — should return 401 when no API key is provided")
        void noApiKeyReturns401() throws Exception {
            mockMvc.perform(get("/api/user/profile"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("Unauthorized"));
        }

        @Test
        @DisplayName("GET /api/user/profile — should return 401 for an invalid API key")
        void invalidApiKeyReturns401() throws Exception {
            mockMvc.perform(get("/api/user/profile")
                            .header(API_KEY_HEADER, INVALID_KEY))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ──────────────────────────────────────────────────
    // Authorization — Role-based Access
    // ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Authorization — Role-based Access")
    class RoleBasedAccess {

        @Test
        @DisplayName("Admin key → /api/user/profile should return 200")
        void adminKeyCanAccessUserEndpoints() throws Exception {
            mockMvc.perform(get("/api/user/profile")
                            .header(API_KEY_HEADER, ADMIN_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.keyName").value("admin-service"));
        }

        @Test
        @DisplayName("Admin key → /api/admin/dashboard should return 200")
        void adminKeyCanAccessAdminEndpoints() throws Exception {
            mockMvc.perform(get("/api/admin/dashboard")
                            .header(API_KEY_HEADER, ADMIN_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dashboard").value("Admin Dashboard"));
        }

        @Test
        @DisplayName("Read-only key → /api/admin/dashboard should return 403")
        void readOnlyKeyCannotAccessAdminEndpoints() throws Exception {
            mockMvc.perform(get("/api/admin/dashboard")
                            .header(API_KEY_HEADER, READONLY_KEY))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error").value("Forbidden"));
        }

        @Test
        @DisplayName("Analytics key → /api/analytics/metrics should return 200")
        void analyticsKeyCanAccessAnalyticsEndpoints() throws Exception {
            mockMvc.perform(get("/api/analytics/metrics")
                            .header(API_KEY_HEADER, ANALYTICS_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.metrics").exists());
        }

        @Test
        @DisplayName("Read-only key → /api/analytics/metrics should return 403")
        void readOnlyKeyCannotAccessAnalyticsEndpoints() throws Exception {
            mockMvc.perform(get("/api/analytics/metrics")
                            .header(API_KEY_HEADER, READONLY_KEY))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Read-only key → /api/user/resources should return 200")
        void readOnlyKeyCanAccessUserResources() throws Exception {
            mockMvc.perform(get("/api/user/resources")
                            .header(API_KEY_HEADER, READONLY_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(3));
        }
    }
}
