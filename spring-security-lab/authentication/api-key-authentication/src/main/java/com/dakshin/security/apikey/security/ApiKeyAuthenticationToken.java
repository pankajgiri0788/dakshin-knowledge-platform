package com.dakshin.security.apikey.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Custom {@link org.springframework.security.core.Authentication} token
 * representing a successfully authenticated API key.
 *
 * <p>The {@code principal} is the human-readable key name (e.g. "admin-service"),
 * and the {@code credentials} hold the raw API key value.
 */
public class ApiKeyAuthenticationToken extends AbstractAuthenticationToken {

    private final String principal;  // key name
    private final String credentials; // raw API key

    /**
     * Creates an <b>authenticated</b> token.
     */
    public ApiKeyAuthenticationToken(String principal,
                                     String credentials,
                                     Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.credentials = credentials;
        setAuthenticated(true);
    }

    /**
     * Creates an <b>unauthenticated</b> token (pre-verification).
     */
    public ApiKeyAuthenticationToken(String credentials) {
        super(null);
        this.principal = null;
        this.credentials = credentials;
        setAuthenticated(false);
    }

    @Override
    public String getCredentials() {
        return credentials;
    }

    @Override
    public String getPrincipal() {
        return principal;
    }
}
