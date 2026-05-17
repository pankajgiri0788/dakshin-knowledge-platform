# 🔒 Spring Security Lab

> **Dakshin Knowledge Platform** — Comprehensive Spring Security reference implementations.

---

## 🗂️ Lab Modules

### Authentication

| Module | Status | Description |
|--------|--------|-------------|
| [API Key Authentication](./authentication/api-key-authentication/) | ✅ Complete | Header-based API key auth with RBAC, custom filters, JSON error responses |
| [Basic Authentication](./authentication/basic-authentication/) | 📋 Planned | HTTP Basic auth with in-memory/DB user store |
| [Form Authentication](./authentication/form-authentication/) | 📋 Planned | Form-based login with CSRF protection |
| [JWT Authentication](./authentication/jwt-authentication/) | 📋 Planned | Stateless JWT token auth with refresh tokens |
| [OAuth2](./authentication/oauth2/) | 📋 Planned | OAuth2 authorization code & client credentials flows |
| [OpenID Connect](./authentication/openid-connect/) | 📋 Planned | OIDC authentication with Google/GitHub providers |
| [LDAP Authentication](./authentication/ldap-authentication/) | 📋 Planned | Enterprise LDAP/Active Directory integration |
| [SAML Authentication](./authentication/saml-authentication/) | 📋 Planned | SAML 2.0 SSO integration |
| [Session Authentication](./authentication/session-authentication/) | 📋 Planned | Session management, concurrent sessions, session fixation |
| [Stateless Authentication](./authentication/stateless-authentication/) | 📋 Planned | Comparison of stateless auth strategies |

### Other Labs

| Module | Status | Description |
|--------|--------|-------------|
| [Authorization](./authorization/) | 📋 Planned | Role-based, permission-based, ACL |
| [CORS](./cors/) | 📋 Planned | Cross-origin resource sharing configuration |
| [Cryptography](./cryptography/) | 📋 Planned | Password encoders, encryption, key management |
| [Exception Handling](./exception-handling/) | 📋 Planned | Security exception handling patterns |
| [OWASP Top 10](./owasp-top10/) | 📋 Planned | Protection against common vulnerabilities |
| [Testing](./testing/) | 📋 Planned | Security testing strategies and patterns |
| [Observability](./observability/) | 📋 Planned | Security audit logging, metrics |
| [Deployment](./deployment/) | 📋 Planned | Production security configurations |

---

## 🧭 Getting Started

Each module is a **standalone Spring Boot project** with:

```
module/
├── docs/
│   ├── architecture/    ← Architecture documents
│   ├── walkthrough/     ← Step-by-step learning guides
│   └── INDEX.md         ← Documentation navigation
├── src/                 ← Complete source code
├── pom.xml              ← Maven build file
└── README.md            ← Quick start & API reference
```

### Architecture Diagrams

Cross-cutting architecture diagrams are stored at the platform level:
- [`architecture-diagrams/authentication-flows/`](../architecture-diagrams/authentication-flows/) — Authentication flow diagrams

---

## 📚 Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.x |
| Spring Security | 6.x |
| Maven | 3.9.9 |
| JUnit 5 | Latest |

---

*Part of the [Dakshin Knowledge Platform](..)*
