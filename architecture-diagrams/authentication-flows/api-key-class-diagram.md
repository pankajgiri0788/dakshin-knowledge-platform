# API Key Authentication — Class Diagram

> Source file for the API Key Authentication class diagram.  
> Render with any Mermaid-compatible tool.

```mermaid
classDiagram
    direction TB

    class ApiKeyAuthenticationApplication {
        +main(String[] args) void
    }

    class ApiKeyProperties {
        -String headerName
        -List~ApiKeyEntry~ keys
        +getHeaderName() String
        +getKeys() List~ApiKeyEntry~
    }

    class ApiKeyEntry {
        -String name
        -String key
        -String roles
        +getName() String
        +getKey() String
        +getRoles() String
    }

    class SecurityConfig {
        -ApiKeyAuthenticationFilter apiKeyAuthenticationFilter
        -ApiKeyAuthenticationEntryPoint authenticationEntryPoint
        -ApiKeyAccessDeniedHandler accessDeniedHandler
        +securityFilterChain(HttpSecurity) SecurityFilterChain
    }

    class ApiKeyAuthenticationFilter {
        -ApiKeyProperties apiKeyProperties
        #doFilterInternal(request, response, filterChain) void
    }

    class ApiKeyAuthenticationToken {
        -String principal
        -String credentials
        +getCredentials() String
        +getPrincipal() String
    }

    class ApiKeyAuthenticationEntryPoint {
        -ObjectMapper objectMapper
        +commence(request, response, authException) void
    }

    class ApiKeyAccessDeniedHandler {
        -ObjectMapper objectMapper
        +handle(request, response, accessDeniedException) void
    }

    class PublicController {
        +health() ResponseEntity
        +info() ResponseEntity
    }

    class UserController {
        +profile(Authentication) ResponseEntity
        +resources() ResponseEntity
    }

    class AdminController {
        +dashboard() ResponseEntity
        +registeredKeys() ResponseEntity
        +settings() ResponseEntity
    }

    class AnalyticsController {
        +metrics() ResponseEntity
        +reports() ResponseEntity
    }

    %% Relationships
    ApiKeyProperties *-- ApiKeyEntry : contains
    ApiKeyAuthenticationFilter --> ApiKeyProperties : reads config
    ApiKeyAuthenticationFilter ..> ApiKeyAuthenticationToken : creates
    SecurityConfig --> ApiKeyAuthenticationFilter : registers
    SecurityConfig --> ApiKeyAuthenticationEntryPoint : configures
    SecurityConfig --> ApiKeyAccessDeniedHandler : configures

    %% Inheritance
    ApiKeyAuthenticationFilter --|> OncePerRequestFilter : extends
    ApiKeyAuthenticationToken --|> AbstractAuthenticationToken : extends
    ApiKeyAuthenticationEntryPoint ..|> AuthenticationEntryPoint : implements
    ApiKeyAccessDeniedHandler ..|> AccessDeniedHandler : implements

    %% Spring Security interfaces
    class OncePerRequestFilter {
        <<abstract>>
        #doFilterInternal()
    }
    class AbstractAuthenticationToken {
        <<abstract>>
        +getAuthorities()
        +isAuthenticated()
    }
    class AuthenticationEntryPoint {
        <<interface>>
        +commence()
    }
    class AccessDeniedHandler {
        <<interface>>
        +handle()
    }
```
