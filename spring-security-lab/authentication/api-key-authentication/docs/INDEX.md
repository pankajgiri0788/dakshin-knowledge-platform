# 📚 API Key Authentication — Documentation Index

> Quick navigation for all docs in this module.

---

## 📐 Architecture

| Document | Description |
|----------|-------------|
| [ARCHITECTURE.md](./architecture/ARCHITECTURE.md) | Full architecture document — components, filter chain, authorization model, production evolution |

## 📖 Walkthrough Series

Read in order for a complete understanding:

| # | Document | Topics | Time |
|---|----------|--------|------|
| 1 | [01-CONCEPTS.md](./walkthrough/01-CONCEPTS.md) | API key auth basics, comparison table, filter chain internals, SecurityContext, ROLE_ prefix | ~15 min |
| 2 | [02-IMPLEMENTATION.md](./walkthrough/02-IMPLEMENTATION.md) | Step-by-step build — config properties, auth token, filter, error handlers, security config | ~20 min |
| 3 | [03-TESTING.md](./walkthrough/03-TESTING.md) | Test strategy, MockMvc, test matrix, cURL commands, testing patterns | ~15 min |
| 4 | [04-INTERVIEW-QA.md](./walkthrough/04-INTERVIEW-QA.md) | Beginner → Advanced Q&A, production evolution, revision cheat sheet | ~15 min |

## 🏗️ Architecture Diagrams (Platform Level)

Located at `architecture-diagrams/authentication-flows/`:

| Diagram | Description |
|---------|-------------|
| [Sequence Diagram](../../../architecture-diagrams/authentication-flows/api-key-sequence-diagram.md) | 4-scenario flow: valid key, wrong role, no key, public endpoint |
| [Class Diagram](../../../architecture-diagrams/authentication-flows/api-key-class-diagram.md) | Full class hierarchy with Spring Security interfaces |
| [Component Diagram](../../../architecture-diagrams/authentication-flows/api-key-component-diagram.md) | System-level view: clients → filters → controllers |

## 📋 Project README

| Document | Description |
|----------|-------------|
| [README.md](../README.md) | Quick start, preconfigured keys, all cURL examples, tech stack |
