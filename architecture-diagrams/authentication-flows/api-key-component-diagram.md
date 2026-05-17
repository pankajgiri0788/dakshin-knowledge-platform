# API Key Authentication — Component Diagram

> Source file for the API Key Authentication component/container diagram.  
> Render with any Mermaid-compatible tool.

```mermaid
graph TB
    subgraph Client["Client / Consumer"]
        C1["Admin Service"]
        C2["Read-Only Client"]
        C3["Analytics Service"]
    end

    subgraph SpringBoot["Spring Boot Application :8080"]
        subgraph FilterChain["Security Filter Chain"]
            F1["ApiKeyAuthenticationFilter<br/>(OncePerRequestFilter)"]
            F2["AuthorizationFilter<br/>(Built-in)"]
            F3["ExceptionTranslationFilter<br/>(Built-in)"]
        end

        subgraph Config["Configuration"]
            CFG["ApiKeyProperties<br/>(@ConfigurationProperties)"]
            YML[("application.yml<br/>API Key Registry")]
        end

        subgraph ErrorHandlers["Error Handlers"]
            EP["AuthenticationEntryPoint<br/>(401 JSON)"]
            AD["AccessDeniedHandler<br/>(403 JSON)"]
        end

        subgraph Controllers["REST Controllers"]
            PUB["/api/public/**<br/>PublicController<br/>(No Auth)"]
            USR["/api/user/**<br/>UserController<br/>(Authenticated)"]
            ADM["/api/admin/**<br/>AdminController<br/>(ROLE_ADMIN)"]
            ANL["/api/analytics/**<br/>AnalyticsController<br/>(ROLE_ANALYTICS)"]
        end
    end

    C1 -->|"X-API-KEY: admin-key<br/>ROLE_ADMIN, ROLE_USER"| F1
    C2 -->|"X-API-KEY: readonly-key<br/>ROLE_USER"| F1
    C3 -->|"X-API-KEY: analytics-key<br/>ROLE_ANALYTICS, ROLE_USER"| F1

    F1 -->|"Validate & Authenticate"| F2
    F1 -.->|"Reads key config"| CFG
    CFG -.->|"Binds"| YML
    F2 -->|"Authorized"| Controllers
    F2 -->|"403"| AD
    F3 -->|"401"| EP

    style C1 fill:#4CAF50,color:#fff
    style C2 fill:#2196F3,color:#fff
    style C3 fill:#FF9800,color:#fff
    style PUB fill:#81C784,color:#000
    style USR fill:#64B5F6,color:#000
    style ADM fill:#E57373,color:#fff
    style ANL fill:#FFB74D,color:#000
```
