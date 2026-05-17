# 📖 Walkthrough Part 3 — Testing & Verification

> **Time**: ~15 minutes reading

---

## Testing Strategy

The tests use **Spring Boot's MockMvc** — an in-memory HTTP client that invokes the full filter chain without starting a real server.

```java
@SpringBootTest          // Loads full application context
@AutoConfigureMockMvc    // Configures MockMvc with security filters
class ApiKeyAuthenticationApplicationTests {
    @Autowired MockMvc mockMvc;
}
```

---

## Test Matrix

### 1. Public Endpoints — No Auth Required

```java
// ✅ Health check is public
mockMvc.perform(get("/api/public/health"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.status").value("UP"));
```

**Verifies**: `requestMatchers("/api/public/**").permitAll()` works correctly.

### 2. Missing API Key → 401

```java
// ❌ No header → Unauthorized
mockMvc.perform(get("/api/user/profile"))
    .andExpect(status().isUnauthorized())
    .andExpect(jsonPath("$.error").value("Unauthorized"));
```

**Verifies**: `ApiKeyAuthenticationEntryPoint` returns proper JSON 401.

### 3. Invalid API Key → 401

```java
// ❌ Wrong key → Unauthorized
mockMvc.perform(get("/api/user/profile")
        .header("X-API-KEY", "this-key-does-not-exist"))
    .andExpect(status().isUnauthorized());
```

**Verifies**: Filter skips invalid keys, leaving request unauthenticated.

### 4. Valid Key, Correct Role → 200

```java
// ✅ Admin key can access admin endpoints
mockMvc.perform(get("/api/admin/dashboard")
        .header("X-API-KEY", "dakshin-admin-api-key-2026-xK9mP2vL"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.dashboard").value("Admin Dashboard"));
```

**Verifies**: Full happy path — filter authenticates, authorization passes.

### 5. Valid Key, Wrong Role → 403

```java
// ❌ Read-only key cannot access admin endpoints
mockMvc.perform(get("/api/admin/dashboard")
        .header("X-API-KEY", "dakshin-readonly-api-key-2026-qR7nT4wJ"))
    .andExpect(status().isForbidden())
    .andExpect(jsonPath("$.error").value("Forbidden"));
```

**Verifies**: `ApiKeyAccessDeniedHandler` returns proper JSON 403.

---

## Test Coverage Summary

| # | Scenario | Key Used | Endpoint | Expected |
|---|----------|----------|----------|----------|
| 1 | Public endpoint, no key | None | `/api/public/health` | 200 |
| 2 | Public endpoint, no key | None | `/api/public/info` | 200 |
| 3 | Protected endpoint, no key | None | `/api/user/profile` | 401 |
| 4 | Protected endpoint, invalid key | Invalid | `/api/user/profile` | 401 |
| 5 | Admin endpoint, admin key | Admin | `/api/admin/dashboard` | 200 |
| 6 | Admin endpoint, read-only key | Read-only | `/api/admin/dashboard` | 403 |
| 7 | Analytics endpoint, analytics key | Analytics | `/api/analytics/metrics` | 200 |
| 8 | Analytics endpoint, read-only key | Read-only | `/api/analytics/metrics` | 403 |
| 9 | User endpoint, read-only key | Read-only | `/api/user/resources` | 200 |

---

## Manual Testing with cURL

### Start the app:
```bash
./mvnw spring-boot:run
```

### Quick smoke test:
```bash
# Public (no auth)
curl -s http://localhost:8080/api/public/health | jq

# Authenticated
curl -s -H "X-API-KEY: dakshin-readonly-api-key-2026-qR7nT4wJ" \
  http://localhost:8080/api/user/profile | jq

# Admin (should work)
curl -s -H "X-API-KEY: dakshin-admin-api-key-2026-xK9mP2vL" \
  http://localhost:8080/api/admin/dashboard | jq

# Admin with wrong key (should 403)
curl -s -H "X-API-KEY: dakshin-readonly-api-key-2026-qR7nT4wJ" \
  http://localhost:8080/api/admin/dashboard | jq

# No key (should 401)
curl -s http://localhost:8080/api/user/profile | jq
```

---

## Key Testing Patterns to Remember

### 1. Use `@Nested` for Grouping

```java
@Nested
@DisplayName("Public Endpoints")
class PublicEndpoints { ... }
```

Groups related tests visually in test reports.

### 2. Use Constants for Keys

```java
private static final String ADMIN_KEY = "dakshin-admin-api-key-2026-xK9mP2vL";
```

Avoids magic strings scattered across tests.

### 3. Test Both Success and Failure

For every endpoint, test:
- ✅ The key that **should** have access → 200
- ❌ The key that **should NOT** have access → 403
- ❌ No key at all → 401

---

## Next Steps

Continue to [Part 4 — Interview Q&A →](./04-INTERVIEW-QA.md)
