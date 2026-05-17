package com.dakshin.security.apikey.config;

import com.dakshin.security.apikey.security.ApiKeyAccessDeniedHandler;
import com.dakshin.security.apikey.security.ApiKeyAuthenticationEntryPoint;
import com.dakshin.security.apikey.security.ApiKeyAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for API Key authentication.
 *
 * <h3>Security Design</h3>
 * <ul>
 *   <li><b>Stateless</b> — No HTTP session is created; every request must carry an API key.</li>
 *   <li><b>CSRF disabled</b> — Appropriate for stateless API-only services.</li>
 *   <li><b>Role-based access</b> — Endpoints are protected by roles configured per API key.</li>
 *   <li><b>Custom error handling</b> — JSON responses for 401 and 403 errors.</li>
 * </ul>
 *
 * <h3>Endpoint Authorization</h3>
 * <table>
 *   <tr><th>Path</th><th>Access</th></tr>
 *   <tr><td>/api/public/**</td><td>Permit all (no API key required)</td></tr>
 *   <tr><td>/api/admin/**</td><td>ROLE_ADMIN only</td></tr>
 *   <tr><td>/api/analytics/**</td><td>ROLE_ANALYTICS only</td></tr>
 *   <tr><td>/api/**</td><td>Any authenticated API key</td></tr>
 * </table>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // enables @PreAuthorize, @Secured, etc.
@RequiredArgsConstructor
public class SecurityConfig {

    private final ApiKeyAuthenticationFilter apiKeyAuthenticationFilter;
    private final ApiKeyAuthenticationEntryPoint authenticationEntryPoint;
    private final ApiKeyAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF — we're a stateless API
                .csrf(AbstractHttpConfigurer::disable)

                // Stateless session management
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Register the API Key filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // Endpoint authorization rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/analytics/**").hasRole("ANALYTICS")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )

                // Custom error handling
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                );

        return http.build();
    }
}
