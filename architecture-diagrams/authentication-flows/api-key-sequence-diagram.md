# API Key Authentication — Sequence Diagram

> Source file for the API Key Authentication sequence diagram.  
> Render with any Mermaid-compatible tool.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant F as ApiKeyAuthenticationFilter
    participant P as ApiKeyProperties
    participant SC as SecurityContextHolder
    participant AF as AuthorizationFilter
    participant EP as AuthenticationEntryPoint
    participant AD as AccessDeniedHandler
    participant CT as REST Controller

    Note over C,CT: ── Scenario 1: Valid Key, Correct Role ──

    C->>F: GET /api/admin/dashboard<br/>X-API-KEY: admin-key
    F->>P: Lookup key in registered keys
    P-->>F: Match found: name=admin-service, roles=ADMIN,USER
    F->>F: Create ApiKeyAuthenticationToken
    F->>SC: Set authenticated token
    F->>AF: Continue filter chain
    AF->>AF: Check: /api/admin/** requires ROLE_ADMIN
    AF->>AF: Token has ROLE_ADMIN ✓
    AF->>CT: Forward to AdminController
    CT-->>C: 200 OK {"dashboard": "Admin Dashboard"}

    Note over C,CT: ── Scenario 2: Valid Key, Wrong Role ──

    C->>F: GET /api/admin/dashboard<br/>X-API-KEY: readonly-key
    F->>P: Lookup key in registered keys
    P-->>F: Match found: name=read-only-client, roles=USER
    F->>F: Create ApiKeyAuthenticationToken
    F->>SC: Set authenticated token
    F->>AF: Continue filter chain
    AF->>AF: Check: /api/admin/** requires ROLE_ADMIN
    AF->>AF: Token has only ROLE_USER ✗
    AF->>AD: AccessDeniedException
    AD-->>C: 403 Forbidden {"error": "Forbidden"}

    Note over C,CT: ── Scenario 3: No API Key ──

    C->>F: GET /api/user/profile<br/>(no header)
    F->>F: No X-API-KEY header found
    F->>AF: Continue filter chain (no auth set)
    AF->>AF: Check: /api/** requires authenticated
    AF->>AF: No authentication in SecurityContext ✗
    AF->>EP: AuthenticationException
    EP-->>C: 401 Unauthorized {"error": "Unauthorized"}

    Note over C,CT: ── Scenario 4: Public Endpoint ──

    C->>F: GET /api/public/health<br/>(no header)
    F->>F: No X-API-KEY header found
    F->>AF: Continue filter chain (no auth set)
    AF->>AF: Check: /api/public/** is permitAll()
    AF->>CT: Forward to PublicController
    CT-->>C: 200 OK {"status": "UP"}
```
