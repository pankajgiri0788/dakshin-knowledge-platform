# 🗄️ Datastore Lab

> **Dakshin Knowledge Platform** — Hands-on labs for database technologies, migration strategies, and performance engineering.

---

## 🎯 Overview

This module provides practical, production-ready reference implementations for working with various database technologies in a Spring Boot ecosystem. Each lab is designed to teach a specific concept through runnable code, schema examples, and documented best practices.

---

## 🗂️ Lab Modules

```
datastore-lab/
├── migration/              ← Database migration with Flyway & Liquibase
├── multi-datasource/       ← Multi-datasource configuration in Spring Boot
├── nosql-databases/        ← MongoDB, Redis, Elasticsearch, Cassandra labs
├── performance/            ← Query optimization, indexing, connection pooling
├── relational-databases/   ← PostgreSQL, MySQL, H2 — schema design & JPA
└── spring-data/            ← Spring Data JPA, JDBC, R2DBC patterns
```

| Module | Description | Status |
|--------|-------------|--------|
| [Migration](./migration/) | Schema versioning and migration using Flyway and Liquibase | 📋 Planned |
| [Multi-Datasource](./multi-datasource/) | Configuring multiple databases in a single Spring Boot application | 📋 Planned |
| [NoSQL Databases](./nosql-databases/) | Labs for MongoDB, Redis, Elasticsearch, and Cassandra | 📋 Planned |
| [Performance](./performance/) | Query optimization, indexing strategies, connection pool tuning | 📋 Planned |
| [Relational Databases](./relational-databases/) | PostgreSQL, MySQL, H2 — schema design, JPA mappings, and queries | 📋 Planned |
| [Spring Data](./spring-data/) | Spring Data JPA repositories, JDBC templates, R2DBC reactive access | 📋 Planned |

---

## 🧰 Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Runtime |
| Spring Boot 3.5.x | Application framework |
| Spring Data JPA | ORM & repository abstraction |
| Spring Data JDBC | Lightweight JDBC access |
| Spring Data R2DBC | Reactive database access |
| PostgreSQL | Primary relational database |
| MySQL | Alternative relational database |
| H2 | In-memory database for testing |
| MongoDB | Document database |
| Redis | In-memory cache & data store |
| Flyway | SQL-based database migration |
| Liquibase | XML/YAML-based database migration |
| Docker Compose | Local database provisioning |

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose

### Run a Lab

```bash
# Navigate to a specific lab
cd relational-databases

# Start required database containers
docker compose up -d

# Build and run the Spring Boot project
mvn spring-boot:run
```

---

## 📐 Module Structure

Each lab module follows a consistent structure:

```
module/
├── docs/                ← Architecture notes & walkthroughs
├── src/                 ← Complete source code
├── docker-compose.yml   ← Database containers
├── pom.xml              ← Maven build file
└── README.md            ← Module-specific instructions
```

---

*Part of the [Dakshin Knowledge Platform](..)*
