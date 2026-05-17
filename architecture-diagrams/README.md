# 🏗️ Architecture Diagrams

> **Dakshin Knowledge Platform** — Enterprise architecture and system design diagram library.

---

## 🎯 Overview

This module is a curated collection of architecture diagrams covering multiple notations, standards, and perspectives. Use these as references for technical documentation, system design interviews, stakeholder presentations, and project planning.

---

## 🗂️ Diagram Modules

```
architecture-diagrams/
├── archimate/                ← ArchiMate enterprise architecture models
├── authentication-flows/     ← Authentication & authorization flow diagrams
├── bpmn/                     ← Business Process Model and Notation diagrams
├── c4-model/                 ← C4 architecture model (Context, Container, Component, Code)
├── cloud-architecture/       ← Cloud-native architecture patterns (AWS, GCP, Azure)
├── deployment-architecture/  ← Deployment topology and infrastructure diagrams
├── diagrams-source-files/    ← Editable source files (Draw.io, PlantUML, etc.)
├── kafka-event-flow/         ← Kafka event-driven architecture flow diagrams
├── networking/               ← Network topology and security zone diagrams
├── security-architecture/    ← Security architecture and threat model diagrams
├── system-design/            ← High-level & low-level system design blueprints
└── uml/                      ← UML class, sequence, activity, and state diagrams
```

| Module | Description | Status |
|--------|-------------|--------|
| [ArchiMate](./archimate/) | Enterprise architecture models using the ArchiMate standard | 📋 Planned |
| [Authentication Flows](./authentication-flows/) | Visual flows for API Key, JWT, OAuth2, SAML, and session-based auth | ✅ In Progress |
| [BPMN](./bpmn/) | Business process diagrams for workflow automation | 📋 Planned |
| [C4 Model](./c4-model/) | Context, Container, Component, and Code level architecture views | 📋 Planned |
| [Cloud Architecture](./cloud-architecture/) | Reference architectures for AWS, GCP, and Azure deployments | 📋 Planned |
| [Deployment Architecture](./deployment-architecture/) | Kubernetes, Docker Compose, and bare-metal deployment topologies | 📋 Planned |
| [Diagrams Source Files](./diagrams-source-files/) | Editable source files for all diagrams (Draw.io, PlantUML, Mermaid) | 📋 Planned |
| [Kafka Event Flow](./kafka-event-flow/) | Event-driven architecture patterns with Apache Kafka | 📋 Planned |
| [Networking](./networking/) | Network topology, load balancing, and security zone diagrams | 📋 Planned |
| [Security Architecture](./security-architecture/) | Security architecture, threat models, and zero-trust patterns | 📋 Planned |
| [System Design](./system-design/) | High-level and low-level system design reference blueprints | 📋 Planned |
| [UML](./uml/) | Class, sequence, activity, state, and component UML diagrams | 📋 Planned |

---

## 🛠️ Tools & Formats

| Tool | Use Case |
|------|----------|
| [Draw.io / diagrams.net](https://app.diagrams.net/) | General-purpose diagramming |
| [PlantUML](https://plantuml.com/) | Text-based UML and sequence diagrams |
| [Mermaid](https://mermaid.js.org/) | Markdown-embedded diagrams |
| [Structurizr](https://structurizr.com/) | C4 model as code |
| [Archi](https://www.archimatetool.com/) | ArchiMate modeling |

---

## 📐 Conventions

- **File Naming**: `<domain>-<diagram-type>-<version>.{png,svg,drawio,puml}`
- **Exports**: Store both the editable source and a rendered PNG/SVG export.
- **Versioning**: Use semantic versioning in filenames when diagrams evolve.

---

*Part of the [Dakshin Knowledge Platform](..)*
