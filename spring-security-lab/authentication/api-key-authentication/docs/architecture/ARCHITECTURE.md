# 🏗️ API Key Authentication — Architecture Document

> **Module**: `spring-security-lab/authentication/api-key-authentication`  
> **Version**: 1.0.0  
> **Last Updated**: 2026-05-17  
> **Author**: Dakshin Knowledge Platform

---

## 1. Overview

This module implements a **header-based API Key authentication** mechanism using Spring Security 6.x's filter-chain architecture. It replaces the default form-login and HTTP Basic authentication with a custom `OncePerRequestFilter` that validates API keys carried in HTTP headers.

### 1.1 Problem Statement

REST APIs need a lightweight, stateless authentication mechanism for service-to-service communication where OAuth2/JWT may be overkill. API keys provide:
- Simple credential management
- Per-client role assignment
- No token refresh complexity
- Easy integration for third-party consumers

### 1.2 Design Goals

| Goal | Approach |
|------|----------|
| **Stateless** | No HTTP session; every request carries its own credential |
| **Pluggable** | Keys defined in config; swappable to DB/Vault in production |
| **Role-based** | Each key maps to one or more Spring Security roles |
| **Defense-in-depth** | URL-level + method-level authorization |
| **API-friendly** | JSON error responses (no HTML redirects) |

---

## 2. Component Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                    │
│                                                              │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                  Security Filter Chain                   │ │
│  │                                                         │ │
│  │  ┌───────────────────────────────────────────────────┐  │ │
│  │  │         ApiKeyAuthenticationFilter                │  │ │
│  │  │         (OncePerRequestFilter)                    │  │ │
│  │  │                                                   │  │ │
│  │  │  ┌─────────────┐    ┌──────────────────────────┐ │  │ │
│  │  │  │ Read Header │───▶│ Lookup in ApiKeyProperties│ │  │ │
│  │  │  │ X-API-KEY   │    │ (application.yml binding) │ │  │ │
│  │  │  └─────────────┘    └───────────┬──────────────┘ │  │ │
│  │  │                                 │                 │  │ │
│  │  │                    ┌────────────┴────────────┐    │  │ │
│  │  │                    │ ApiKeyAuthenticationToken│    │  │ │
│  │  │                    │ (principal + roles)      │    │  │ │
│  │  │                    └────────────┬────────────┘    │  │ │
│  │  └──────────────────────────────────┼───────────────┘  │ │
│  │                                     │                   │ │
│  │                          SecurityContextHolder          │ │
│  │                                     │                   │ │
│  │  ┌──────────────────────────────────┼───────────────┐  │ │
│  │  │        Authorization Rules                       │  │ │
│  │  │                                                  │  │ │
│  │  │   /api/public/**    → permitAll()                │  │ │
│  │  │   /api/admin/**     → hasRole("ADMIN")           │  │ │
│  │  │   /api/analytics/** → hasRole("ANALYTICS")       │  │ │
│  │  │   /api/**           → authenticated()            │  │ │
│  │  └──────────────────────────────────────────────────┘  │ │
│  │                                                         │ │
│  │  ┌─────────────────────┐  ┌──────────────────────────┐ │ │
│  │  │ AuthenticationEntry │  │ AccessDeniedHandler       │ │ │
│  │  │ Point (401 JSON)    │  │ (403 JSON)               │ │ │
│  │  └─────────────────────┘  └──────────────────────────┘ │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                              │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │              REST Controllers                           │ │
│  │  PublicController │ UserController │ AdminController     │ │
│  │                   │                │ AnalyticsController │ │
│  └─────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────┘
```

---

## 3. Security Filter Chain — Detailed Flow

### 3.1 Request Processing Pipeline

```
HTTP Request
    │
    ▼
┌───────────────────────────────┐
│ 1. ApiKeyAuthenticationFilter │  ◄── Runs BEFORE UsernamePasswordAuthFilter
│    - Extract X-API-KEY header │
│    - Validate against config  │
│    - Set SecurityContext      │
└───────────────┬───────────────┘
                │
                ▼
┌───────────────────────────────┐
│ 2. AuthorizationFilter        │  ◄── Built-in Spring Security
│    - Match URL patterns       │
│    - Check roles/authorities  │
└───────────────┬───────────────┘
                │
          ┌─────┼─────┐
          │     │     │
          ▼     ▼     ▼
       200 OK  401   403
       (JSON)  (JSON) (JSON)
```

### 3.2 Filter Registration

The custom filter is registered **before** `UsernamePasswordAuthenticationFilter` in the chain:

```java
http.addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
```

**Why this position?**
- Must run before any authentication filter that might reject unauthenticated requests
- Spring Security processes filters in order; our filter populates the `SecurityContext`
- Downstream authorization filters then read from `SecurityContext`

### 3.3 Authentication Token Design

```
ApiKeyAuthenticationToken extends AbstractAuthenticationToken
│
├── principal   → Key name (e.g., "admin-service")
├── credentials → Raw API key value
├── authorities → [ROLE_ADMIN, ROLE_USER]
└── authenticated → true (after validation)
```

---

## 4. Configuration Architecture

### 4.1 Properties Binding

```
application.yml                    ApiKeyProperties.java
─────────────────                  ────────────────────────
app:                               @ConfigurationProperties(
  security:                            prefix = "app.security.api-key")
    api-key:                       class ApiKeyProperties {
      header-name: X-API-KEY  ──▶     String headerName;
      keys:                        
        - name: admin          ──▶     List<ApiKeyEntry> keys;
          key: secret-value              ├── String name;
          roles: ADMIN,USER              ├── String key;
                                         └── String roles;
```

### 4.2 Role Mapping

```
YAML roles string       Spring Security authorities
──────────────────       ──────────────────────────
"ADMIN,USER"        ──▶  [ROLE_ADMIN, ROLE_USER]
"USER"              ──▶  [ROLE_USER]
"ANALYTICS,USER"    ──▶  [ROLE_ANALYTICS, ROLE_USER]
```

> **Important**: Spring Security's `hasRole("ADMIN")` internally checks for `ROLE_ADMIN`. The filter adds the `ROLE_` prefix automatically.

---

## 5. Error Handling Architecture

### 5.1 Error Response Matrix

| Scenario | HTTP Status | Handler | Response |
|----------|-------------|---------|----------|
| No API key in header | 401 | `ApiKeyAuthenticationEntryPoint` | `{"error": "Unauthorized", ...}` |
| Invalid API key | 401 | `ApiKeyAuthenticationEntryPoint` | `{"error": "Unauthorized", ...}` |
| Valid key, wrong role | 403 | `ApiKeyAccessDeniedHandler` | `{"error": "Forbidden", ...}` |
| Valid key, correct role | 200 | Controller | Business response |

### 5.2 JSON Error Response Schema

```json
{
    "timestamp": "2026-05-17T12:00:00",
    "status": 401,
    "error": "Unauthorized",
    "message": "Missing or invalid API key. Provide a valid key via the X-API-KEY header.",
    "path": "/api/admin/dashboard"
}
```

---

## 6. Authorization Model

### 6.1 Two-Layer Authorization

```
Layer 1: URL-Based (SecurityConfig.java)
────────────────────────────────────────
authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/public/**").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/analytics/**").hasRole("ANALYTICS")
    .requestMatchers("/api/**").authenticated()
    .anyRequest().permitAll()
)

Layer 2: Method-Based (Controller methods)
──────────────────────────────────────────
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> settings() { ... }
```

### 6.2 Role → Endpoint Access Matrix

| Endpoint | ADMIN | USER | ANALYTICS |
|----------|-------|------|-----------|
| `GET /api/public/*` | ✅ | ✅ | ✅ |
| `GET /api/user/*` | ✅ | ✅ | ✅ |
| `GET /api/admin/*` | ✅ | ❌ 403 | ❌ 403 |
| `GET /api/analytics/*` | ❌ 403 | ❌ 403 | ✅ |

---

## 7. Class Diagram

```
                    ┌──────────────────────────────┐
                    │   @SpringBootApplication      │
                    │  ApiKeyAuthenticationApp       │
                    └──────────────────────────────┘
                                  │
                    ┌─────────────┴──────────────┐
                    │                            │
        ┌───────────▼──────────┐    ┌────────────▼──────────┐
        │   config/             │    │   security/            │
        │                      │    │                        │
        │  ApiKeyProperties    │◄───│  ApiKeyAuthFilter      │
        │  SecurityConfig      │    │  ApiKeyAuthToken       │
        │                      │    │  ApiKeyEntryPoint      │
        └──────────────────────┘    │  ApiKeyAccessDenied    │
                                    └────────────────────────┘
                                              │
                                    ┌─────────▼──────────────┐
                                    │   controller/           │
                                    │                        │
                                    │  PublicController       │
                                    │  UserController         │
                                    │  AdminController        │
                                    │  AnalyticsController    │
                                    └────────────────────────┘
```

---

## 8. Production Evolution Path

```
Current (Lab)                     Production
─────────────                     ──────────
YAML-based keys           ──▶    Database / HashiCorp Vault
Plaintext key storage      ──▶    BCrypt/Argon2 hashed keys
No rate limiting           ──▶    Per-key rate limiting (Bucket4j)
No key expiry              ──▶    TTL-based key rotation
Console logging            ──▶    Structured audit logging (ELK)
No key generation API      ──▶    Admin API for CRUD on keys
Single header auth         ──▶    Header + IP whitelist + HMAC
```
