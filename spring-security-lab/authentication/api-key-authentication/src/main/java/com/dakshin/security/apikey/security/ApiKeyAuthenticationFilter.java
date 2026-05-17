package com.dakshin.security.apikey.security;

import com.dakshin.security.apikey.config.ApiKeyProperties;
import com.dakshin.security.apikey.config.ApiKeyProperties.ApiKeyEntry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * A {@link OncePerRequestFilter} that extracts the API key from the configured
 * HTTP header, validates it against the registered keys, and populates the
 * {@link SecurityContextHolder} with an authenticated
 * {@link ApiKeyAuthenticationToken}.
 *
 * <h3>Flow</h3>
 * <ol>
 *   <li>Read the header value identified by {@link ApiKeyProperties#getHeaderName()}.</li>
 *   <li>If absent or blank → skip (let downstream security handle 401).</li>
 *   <li>Look up the key in the registered list.</li>
 *   <li>If found → build an authenticated token with the configured roles.</li>
 *   <li>If not found → do nothing (request remains unauthenticated).</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyProperties apiKeyProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String headerName = apiKeyProperties.getHeaderName();
        String apiKey = request.getHeader(headerName);

        if (apiKey != null && !apiKey.isBlank()) {
            Optional<ApiKeyEntry> matchedKey = apiKeyProperties.getKeys().stream()
                    .filter(entry -> entry.getKey().equals(apiKey))
                    .findFirst();

            if (matchedKey.isPresent()) {
                ApiKeyEntry entry = matchedKey.get();

                // Convert comma-separated roles to Spring Security authorities prefixed with ROLE_
                String[] roles = entry.getRoles().split(",");
                String[] authorities = new String[roles.length];
                for (int i = 0; i < roles.length; i++) {
                    authorities[i] = "ROLE_" + roles[i].trim();
                }

                ApiKeyAuthenticationToken authToken = new ApiKeyAuthenticationToken(
                        entry.getName(),
                        apiKey,
                        AuthorityUtils.createAuthorityList(authorities)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Authenticated API key [{}] with roles {}", entry.getName(), entry.getRoles());
            } else {
                log.warn("Invalid API key received from {}", request.getRemoteAddr());
            }
        }

        filterChain.doFilter(request, response);
    }
}
