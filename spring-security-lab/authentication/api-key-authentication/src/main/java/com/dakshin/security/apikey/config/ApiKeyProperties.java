package com.dakshin.security.apikey.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Binds the {@code app.security.api-key.*} properties from application.yml.
 *
 * <p>Example configuration:
 * <pre>
 * app:
 *   security:
 *     api-key:
 *       header-name: X-API-KEY
 *       keys:
 *         - name: admin-service
 *           key: secret-key-value
 *           roles: ADMIN,USER
 * </pre>
 */
@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "app.security.api-key")
public class ApiKeyProperties {

    /** HTTP header name used to transmit the API key (default: X-API-KEY). */
    @NotBlank
    private String headerName = "X-API-KEY";

    /** List of registered API keys with their associated metadata. */
    @NotEmpty
    @Valid
    private List<ApiKeyEntry> keys;

    @Data
    public static class ApiKeyEntry {

        /** A human-readable name identifying the key owner / service. */
        @NotBlank
        private String name;

        /** The secret API key value. */
        @NotBlank
        private String key;

        /** Comma-separated list of roles granted to this key. */
        @NotBlank
        private String roles;
    }
}
