# 📖 Walkthrough Part 2 — Step-by-Step Implementation

> **Time**: ~20 minutes reading

---

## Step 1: Configuration Properties

The first building block binds YAML config to a Java object using `@ConfigurationProperties`.

### Why this approach?

- **Type-safe** — Compile-time validation instead of runtime `@Value` lookups
- **Testable** — Easy to mock in unit tests
- **Self-documenting** — The Java class IS the config schema

### Key annotations:

```java
@Data                       // Lombok: getters, setters, toString, equals, hashCode
@Validated                  // Enables Jakarta Bean Validation on properties
@Configuration              // Registers as a Spring bean
@ConfigurationProperties(prefix = "app.security.api-key")  // Binds YAML subtree
```

### Validation:

```java
@NotBlank String headerName;   // Must not be null or empty
@NotEmpty List<ApiKeyEntry> keys;  // At least one key must be configured
```

If you start the app without any keys configured, Spring Boot will **fail fast** at startup.

---

## Step 2: Custom Authentication Token

`ApiKeyAuthenticationToken` extends `AbstractAuthenticationToken`:

```java
// Two constructors — one for pre-auth, one for post-auth

// Pre-authentication (raw key, not yet validated)
new ApiKeyAuthenticationToken(rawKeyValue);
// → authenticated = false, principal = null

// Post-authentication (validated, with roles)
new ApiKeyAuthenticationToken(keyName, rawKey, authorities);
// → authenticated = true, principal = "admin-service"
```

### Design Pattern: Value Object

The token is essentially a **value object** carrying:
- **Who** (principal = key name)
- **Proof** (credentials = raw key)
- **Permissions** (authorities = roles)

---

## Step 3: The Authentication Filter

This is the **heart** of the implementation.

### Filter Lifecycle:

```
1. doFilterInternal() is called for every request
2. Read X-API-KEY header value
3. If header is present and non-blank:
   a. Stream through registered keys
   b. Find matching key entry
   c. Convert comma-separated roles → ROLE_* authorities
   d. Create authenticated ApiKeyAuthenticationToken
   e. Set on SecurityContextHolder
4. If no header or no match → do nothing (leave unauthenticated)
5. Always call filterChain.doFilter() — let the chain continue
```

### Critical: Always call `doFilter()`

```java
// ✅ Correct — always continue the chain
filterChain.doFilter(request, response);

// ❌ Wrong — would block all requests without a key
if (apiKey == null) {
    response.sendError(401);
    return;  // DON'T DO THIS
}
```

**Why?** Even if no key is provided, the request might target a public endpoint (`/api/public/**`). The authorization layer should make the permit/deny decision, not the authentication filter.

---

## Step 4: Error Handlers

### 401 — AuthenticationEntryPoint

Triggered when an **unauthenticated** request reaches a **protected** endpoint.

```java
implements AuthenticationEntryPoint {
    void commence(request, response, authException) {
        response.setStatus(401);
        objectMapper.writeValue(response.getOutputStream(), errorBody);
    }
}
```

### 403 — AccessDeniedHandler

Triggered when an **authenticated** request lacks the **required role**.

```java
implements AccessDeniedHandler {
    void handle(request, response, accessDeniedException) {
        response.setStatus(403);
        objectMapper.writeValue(response.getOutputStream(), errorBody);
    }
}
```

### Why custom handlers?

Spring Security's defaults redirect to `/login` (HTML) — useless for REST APIs.

---

## Step 5: Security Configuration

The `SecurityConfig` wires everything together:

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http
        .csrf(disable)                    // No CSRF for stateless APIs
        .sessionManagement(STATELESS)     // No server-side sessions
        .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(rules)     // URL-based authorization
        .exceptionHandling(handlers);     // Custom 401/403
    return http.build();
}
```

### Why disable CSRF?

CSRF protection requires server-side state (CSRF token). Since our API is stateless and authenticated via headers (not cookies), CSRF is unnecessary and would break API calls.

---

## Next Steps

Continue to [Part 3 — Testing & Verification →](./03-TESTING.md)
