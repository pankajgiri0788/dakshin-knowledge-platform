# 📖 Walkthrough Part 4 — Interview Q&A

> **Time**: ~15 minutes reading  
> **Purpose**: Prepare for interviews on Spring Security API Key authentication

---

## Beginner Level Questions

### Q1: What is API Key authentication?

**Answer**: API Key authentication is a mechanism where a client includes a secret token (the API key) in each HTTP request — typically in a header, query parameter, or cookie. The server validates this key against a registry of known keys and grants/denies access accordingly. It's the simplest form of API authentication, suitable for service-to-service communication.

### Q2: Where should the API key be placed — header, query param, or body?

**Answer**: **Header** is the best practice (`X-API-KEY: <value>`).

| Location | Pros | Cons |
|----------|------|------|
| **Header** ✅ | Not logged in URLs, not cached, not visible in browser history | Requires client to set headers |
| Query param ❌ | Easy to test in browser | Visible in server logs, browser history, proxy logs |
| Body ❌ | Hidden from URLs | Only works for POST/PUT, not GET |

### Q3: Why is CSRF disabled in this implementation?

**Answer**: CSRF (Cross-Site Request Forgery) attacks exploit **cookie-based** authentication where the browser automatically sends cookies. Our API uses **header-based** authentication — browsers don't automatically attach custom headers. Therefore, CSRF protection is unnecessary and would require clients to manage CSRF tokens, adding complexity.

---

## Intermediate Level Questions

### Q4: Explain the Spring Security filter chain in this implementation.

**Answer**:

1. **ApiKeyAuthenticationFilter** (custom) — Extracts the `X-API-KEY` header, validates against configured keys, and sets the `SecurityContext` with an authenticated `ApiKeyAuthenticationToken`.

2. **AuthorizationFilter** (built-in) — Reads the `SecurityContext` and enforces URL-based rules:
   - `/api/public/**` → permitAll
   - `/api/admin/**` → hasRole("ADMIN")
   - `/api/**` → authenticated

3. **ExceptionTranslationFilter** (built-in) — Catches security exceptions and delegates to:
   - `ApiKeyAuthenticationEntryPoint` → 401 JSON
   - `ApiKeyAccessDeniedHandler` → 403 JSON

### Q5: Why use `addFilterBefore` instead of `addFilterAfter`?

**Answer**: Our filter must run **before** `UsernamePasswordAuthenticationFilter` because:
- We need to populate the `SecurityContext` before any authorization checks
- If placed after, the `UsernamePasswordAuthenticationFilter` might try to process the request and potentially reject it before our filter gets a chance
- Filter order determines authentication precedence

### Q6: What's the difference between `hasRole()` and `hasAuthority()`?

**Answer**:

```java
hasRole("ADMIN")      // Checks for ROLE_ADMIN (auto-prefixes ROLE_)
hasAuthority("ADMIN") // Checks for ADMIN exactly (no prefix)
```

Our filter creates authorities with the `ROLE_` prefix:
```java
authorities[i] = "ROLE_" + roles[i].trim();
```

So both `hasRole("ADMIN")` and `hasAuthority("ROLE_ADMIN")` would work, but `hasAuthority("ADMIN")` would NOT match.

### Q7: Why extend `OncePerRequestFilter` instead of `GenericFilterBean`?

**Answer**: `OncePerRequestFilter` guarantees the filter executes **exactly once per request**, even if the request is forwarded internally (e.g., error dispatching). `GenericFilterBean` has no such guarantee and could execute multiple times for a single client request.

---

## Advanced Level Questions

### Q8: What are the security risks of this implementation and how would you mitigate them?

**Answer**:

| Risk | Mitigation |
|------|------------|
| **Key in plaintext** (YAML) | Store hashed keys in DB; compare hashes |
| **Key interception** (HTTP) | Enforce HTTPS/TLS only |
| **No key expiry** | Add TTL to keys; implement rotation API |
| **Brute force** | Rate limiting per IP; lockout after N failures |
| **Key leakage in logs** | Mask key values in log statements |
| **No audit trail** | Log all key usage with timestamps and IPs |
| **Timing attacks** | Use constant-time comparison (`MessageDigest.isEqual()`) |

### Q9: How would you evolve this to a production-grade system?

**Answer**:

```
Phase 1: Database-backed keys
  - Store keys in PostgreSQL with BCrypt hashing
  - Admin API for CRUD operations on keys
  - Key metadata: created_at, expires_at, last_used_at

Phase 2: Advanced security
  - Constant-time key comparison
  - Per-key rate limiting (Bucket4j or Redis)
  - IP whitelist per key
  - HMAC signing (key + timestamp + payload)

Phase 3: Observability
  - Structured audit logging (key name, IP, endpoint, result)
  - Metrics (Prometheus): auth_success_total, auth_failure_total
  - Alerting on unusual patterns (Grafana)

Phase 4: Key lifecycle
  - Key rotation without downtime (dual-key period)
  - Automatic key expiry notifications
  - Key revocation with instant effect
```

### Q10: How does `SecurityContextHolder` work with concurrent requests?

**Answer**: By default, `SecurityContextHolder` uses `ThreadLocal` storage strategy (`MODE_THREADLOCAL`). This means:

- Each HTTP request thread gets its own `SecurityContext`
- Concurrent requests are isolated — one request's authentication doesn't leak to another
- When using `STATELESS` session management, the context is created fresh per request and discarded after the response

For reactive applications (WebFlux), you'd use `ReactorContext` instead.

### Q11: Why did you choose `AbstractAuthenticationToken` as the base class?

**Answer**: `AbstractAuthenticationToken` provides:
- Standard implementation of `Authentication` interface
- Built-in `authorities` collection management
- Thread-safe `authenticated` flag with `setAuthenticated()`
- Proper `equals()` and `hashCode()` using authorities
- `eraseCredentials()` support for security

Implementing `Authentication` directly would require reimplementing all of this.

---

## Quick Revision Cheat Sheet

```
API Key Auth Flow:
  Request → Filter → Validate Key → Set SecurityContext → Authorize → Controller

Key Components:
  1. ApiKeyProperties         — Config binding (@ConfigurationProperties)
  2. ApiKeyAuthenticationFilter — Custom filter (OncePerRequestFilter)
  3. ApiKeyAuthenticationToken — Auth token (AbstractAuthenticationToken)
  4. SecurityConfig           — Wires filter chain
  5. EntryPoint / AccessDenied — JSON error handlers

Key Concepts:
  - ROLE_ prefix for hasRole()
  - Stateless = no session
  - CSRF disabled for header auth
  - addFilterBefore(UsernamePasswordAuth)
  - OncePerRequestFilter for guaranteed single execution
```
