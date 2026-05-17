# 📖 Walkthrough Part 1 — Core Concepts

> **Prerequisite**: Basic understanding of Spring Boot and HTTP headers.  
> **Time**: ~15 minutes reading

---

## What is API Key Authentication?

API Key authentication is one of the simplest forms of securing APIs. A client sends a **secret token** (the API key) with every request, typically in an HTTP header. The server validates this key and grants or denies access.

```
Client                                   Server
──────                                   ──────
  │  GET /api/data                         │
  │  Header: X-API-KEY: my-secret-key      │
  │ ──────────────────────────────────────▶ │
  │         Validate key → Resolve roles   │
  │  200 OK  {"data": "..."}               │
  │ ◄────────────────────────────────────── │
```

---

## When to Use API Keys

### ✅ Good Fit

| Scenario | Why |
|----------|-----|
| **Service-to-service** communication | No user identity needed; just verify the calling service |
| **Public APIs** with rate limiting | Identify consumers, enforce quotas |
| **Internal microservices** | Lightweight alternative to OAuth2 for trusted networks |
| **Third-party integrations** | Simple for partners to integrate |

### ❌ Not Ideal For

| Scenario | Better Alternative |
|----------|-------------------|
| User-facing authentication | OAuth2 / OpenID Connect |
| Short-lived tokens needed | JWT with refresh tokens |
| Delegated authorization | OAuth2 scopes |
| Multi-factor auth required | OIDC + MFA providers |

---

## API Keys vs Other Auth Mechanisms

| Feature | API Key | JWT | OAuth2 | Session |
|---------|---------|-----|--------|---------|
| Stateless | ✅ | ✅ | ✅ | ❌ |
| Self-contained claims | ❌ | ✅ | ✅ | ❌ |
| Token expiry built-in | ❌ | ✅ | ✅ | ✅ |
| Simple to implement | ✅ | ⚠️ | ❌ | ✅ |
| Suitable for S2S | ✅ | ✅ | ✅ | ❌ |
| User context | ❌ | ✅ | ✅ | ✅ |
| Revocable instantly | ✅ | ❌ | ⚠️ | ✅ |

---

## Spring Security Filter Chain

Spring Security is built on a **chain of servlet filters**:

```
HTTP Request
    │
    ▼
┌─────────────────────────────────────────┐
│  SecurityContextPersistenceFilter       │  ← Loads/saves SecurityContext
│  HeaderWriterFilter                     │  ← Security headers
│  CsrfFilter                            │  ← CSRF (disabled here)
│  ★ ApiKeyAuthenticationFilter ★         │  ← OUR CUSTOM FILTER
│  UsernamePasswordAuthenticationFilter   │  ← Form login (unused)
│  AuthorizationFilter                    │  ← Checks roles
│  ExceptionTranslationFilter             │  ← Routes errors
└─────────────────────────────────────────┘
    │
    ▼
  Controller
```

### Key Insight

Our filter is positioned **before** `UsernamePasswordAuthenticationFilter`:
1. It runs early — before default auth filters
2. It sets the `SecurityContext` — downstream filters see authenticated request
3. If it doesn't authenticate — the request proceeds unauthenticated

---

## The SecurityContext

The `SecurityContext` holds the **current authentication state**:

```java
// Writing (in our filter)
SecurityContextHolder.getContext().setAuthentication(token);

// Reading (in controllers)
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String keyName = auth.getPrincipal();     // "admin-service"
```

This is a **thread-local** context — each request is isolated.

---

## Role Prefix Convention: ROLE_

| What you write | What Spring checks internally |
|----------------|-------------------------------|
| `hasRole("ADMIN")` | `ROLE_ADMIN` in authorities |
| `hasAuthority("ROLE_ADMIN")` | `ROLE_ADMIN` in authorities |
| `hasAuthority("ADMIN")` | `ADMIN` (no prefix — won't match hasRole) |

Our filter adds the `ROLE_` prefix:
```java
authorities[i] = "ROLE_" + roles[i].trim();
```

---

## Next Steps

Continue to [Part 2 — Step-by-Step Implementation →](./02-IMPLEMENTATION.md)
