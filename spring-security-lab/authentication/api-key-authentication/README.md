# 🔐 Spring Security — API Key Authentication

> **Dakshin Knowledge Platform** · Spring Security Lab

A production-grade implementation of API Key authentication using **Spring Boot 3.5** and **Java 21**. This lab demonstrates how to secure REST APIs using custom API keys transmitted via HTTP headers, with role-based access control (RBAC).

---

## 📐 Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        HTTP Request                             │
│                   Header: X-API-KEY: <key>                      │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                 ApiKeyAuthenticationFilter                       │
│  (OncePerRequestFilter — runs before UsernamePasswordAuth)      │
│                                                                  │
│  1. Extract API key from X-API-KEY header                        │
│  2. Look up key in ApiKeyProperties (application.yml)            │
│  3. If valid → create ApiKeyAuthenticationToken with roles        │
│  4. Set authentication in SecurityContextHolder                  │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                    SecurityFilterChain                            │
│                                                                  │
│  /api/public/**    → permitAll()                                 │
│  /api/admin/**     → hasRole("ADMIN")                            │
│  /api/analytics/** → hasRole("ANALYTICS")                        │
│  /api/**           → authenticated()                             │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                    ┌──────┴──────┐
                    │             │
               401 JSON     403 JSON
          (EntryPoint)   (AccessDenied)
```

## 🗂️ Project Structure

```
src/main/java/com/dakshin/security/apikey/
├── ApiKeyAuthenticationApplication.java    # Boot entry point
├── config/
│   ├── ApiKeyProperties.java              # YAML → Java binding
│   └── SecurityConfig.java                # Security filter chain
├── controller/
│   ├── PublicController.java              # /api/public/** (no auth)
│   ├── UserController.java               # /api/user/**   (any key)
│   ├── AdminController.java              # /api/admin/**  (ADMIN role)
│   └── AnalyticsController.java          # /api/analytics/** (ANALYTICS role)
└── security/
    ├── ApiKeyAuthenticationFilter.java    # Core filter
    ├── ApiKeyAuthenticationToken.java     # Custom auth token
    ├── ApiKeyAuthenticationEntryPoint.java # 401 handler
    └── ApiKeyAccessDeniedHandler.java     # 403 handler
```

## 🚀 Quick Start

### Prerequisites

- **Java 21+** installed
- **Maven 3.9+** (or use the included `mvnw` wrapper)

### Run

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or on Windows
mvnw.cmd spring-boot:run
```

The application starts on **http://localhost:8080**.

### Run Tests

```bash
./mvnw test
```

## 🔑 Preconfigured API Keys

| Key Name            | API Key Value                              | Roles            |
|---------------------|--------------------------------------------|------------------|
| `admin-service`     | `dakshin-admin-api-key-2026-xK9mP2vL`     | ADMIN, USER      |
| `read-only-client`  | `dakshin-readonly-api-key-2026-qR7nT4wJ`  | USER             |
| `analytics-service` | `dakshin-analytics-api-key-2026-hY3bN8cF`  | ANALYTICS, USER  |

> ⚠️ These keys are for **local development only**. In production, inject via environment variables or a secrets manager.

## 📡 API Endpoints

### Public (No API Key Required)

```bash
# Health check
curl http://localhost:8080/api/public/health

# Service info
curl http://localhost:8080/api/public/info
```

### Authenticated (Any Valid Key)

```bash
# View profile
curl -H "X-API-KEY: dakshin-readonly-api-key-2026-qR7nT4wJ" \
     http://localhost:8080/api/user/profile

# List resources
curl -H "X-API-KEY: dakshin-readonly-api-key-2026-qR7nT4wJ" \
     http://localhost:8080/api/user/resources
```

### Admin Only (ADMIN Role Required)

```bash
# Admin dashboard
curl -H "X-API-KEY: dakshin-admin-api-key-2026-xK9mP2vL" \
     http://localhost:8080/api/admin/dashboard

# List registered keys
curl -H "X-API-KEY: dakshin-admin-api-key-2026-xK9mP2vL" \
     http://localhost:8080/api/admin/keys

# Admin settings (also uses @PreAuthorize)
curl -H "X-API-KEY: dakshin-admin-api-key-2026-xK9mP2vL" \
     http://localhost:8080/api/admin/settings
```

### Analytics Only (ANALYTICS Role Required)

```bash
# System metrics
curl -H "X-API-KEY: dakshin-analytics-api-key-2026-hY3bN8cF" \
     http://localhost:8080/api/analytics/metrics

# Reports
curl -H "X-API-KEY: dakshin-analytics-api-key-2026-hY3bN8cF" \
     http://localhost:8080/api/analytics/reports
```

### Error Responses

```bash
# 401 — No API key
curl http://localhost:8080/api/user/profile
# → {"status":401,"error":"Unauthorized","message":"Missing or invalid API key..."}

# 403 — Wrong role
curl -H "X-API-KEY: dakshin-readonly-api-key-2026-qR7nT4wJ" \
     http://localhost:8080/api/admin/dashboard
# → {"status":403,"error":"Forbidden","message":"You do not have permission..."}
```

## 🧠 Key Concepts

### 1. Custom Security Filter

`ApiKeyAuthenticationFilter` extends `OncePerRequestFilter` and runs **before** the default `UsernamePasswordAuthenticationFilter`:

```java
.addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
```

### 2. Configuration Properties Binding

API keys are defined in `application.yml` and bound to `ApiKeyProperties` via `@ConfigurationProperties`:

```yaml
app:
  security:
    api-key:
      header-name: X-API-KEY
      keys:
        - name: admin-service
          key: secret-value
          roles: ADMIN,USER
```

### 3. Dual-layer Authorization

- **URL-level**: Configured in `SecurityConfig` via `authorizeHttpRequests()`
- **Method-level**: Uses `@PreAuthorize("hasRole('ADMIN')")` for defense-in-depth

### 4. Stateless Design

```java
.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
```

No server-side session is created. Every request must carry the API key.

## 🧪 Testing

The project includes comprehensive integration tests in `ApiKeyAuthenticationApplicationTests.java`:

| Test Category              | Scenarios                                          |
|----------------------------|----------------------------------------------------|
| **Public Endpoints**       | Health & info accessible without key               |
| **Authentication Failures**| 401 for missing key, 401 for invalid key           |
| **Role-based Access**      | Admin key → admin ✅, read-only → admin ❌ (403)   |
|                            | Analytics key → analytics ✅, read-only → analytics ❌ |

## 📝 Production Considerations

1. **Key Storage** — Store keys in a database, Vault, or AWS Secrets Manager instead of YAML
2. **Key Rotation** — Implement key expiry and rotation policies
3. **Rate Limiting** — Add request rate limiting per API key
4. **Hashing** — Store hashed keys and compare hashes (never store plaintext)
5. **Audit Logging** — Log all API key usage for compliance
6. **TLS** — Always use HTTPS to prevent key interception

## 📚 Tech Stack

| Technology       | Version |
|------------------|---------|
| Java             | 21      |
| Spring Boot      | 3.5.0   |
| Spring Security  | 6.x     |
| Maven            | 3.9.9   |
| Lombok           | Latest  |
| JUnit 5          | Latest  |

---

*Part of the [Dakshin Knowledge Platform](../../..) — Spring Security Lab*
