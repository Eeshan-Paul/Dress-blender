# DressBlender — Architecture Reference

> **Version:** 2.0 · **Java:** 21 LTS · **Spring Boot:** 3.3.5 · **Pattern:** ACBDA

---

## Table of Contents

1. [Stack Overview](#stack-overview)
2. [ACBDA Pattern](#acbda-pattern)
3. [Package Structure](#package-structure)
4. [Layer Responsibilities](#layer-responsibilities)
5. [Database: jOOQ + Liquibase](#database-jooq--liquibase)
6. [Multi-Environment Config](#multi-environment-config)
7. [Docker Setup](#docker-setup)
8. [Developer Workflow](#developer-workflow)
9. [Key Flows](#key-flows)

---

## Stack Overview

| Concern | Technology |
|---|---|
| Runtime | Java 21 LTS (Eclipse Temurin) |
| Framework | Spring Boot 3.3.5 |
| Web | Spring MVC + Thymeleaf |
| Security | Spring Security + Google OAuth2 / OIDC |
| Database ORM | **jOOQ 3.19** (replaces Spring Data JPA) |
| Migrations | **Liquibase 4.28** (replaces Flyway) |
| Database | PostgreSQL 16 |
| Cache | Redis 7 |
| Async | Spring `@Async` + `ThreadPoolTaskExecutor` |
| AI Engine | IDM-VTON via Google Colab (ngrok) or HuggingFace Spaces (Gradio) |
| Storage | Google Drive API v3 |
| Containerisation | Docker (multi-stage) + Docker Compose |

---

## ACBDA Pattern

The codebase follows the **ACBDA** layered architecture:

```
┌──────────────────────────────────────────────────────────────┐
│  A  ACTIVITY   — HTTP entry points (Spring @Controller)       │
│     activity/  — maps requests → component calls → views      │
├──────────────────────────────────────────────────────────────┤
│  C  COMPONENT  — Business logic (@Service)                    │
│     component/ — orchestrates datastores, validates, decides  │
├──────────────────────────────────────────────────────────────┤
│  B  BUILDER    — Record mapping (@Component)                  │
│     builder/   — converts jOOQ Record → domain Aggregate      │
├──────────────────────────────────────────────────────────────┤
│  D  DATASTORE  — Database access (@Repository)                │
│     datastore/ — all jOOQ DSL queries live here               │
├──────────────────────────────────────────────────────────────┤
│  A  AGGREGATE  — Domain model (Java records)                  │
│     aggregate/ — pure data, no framework deps, immutable      │
└──────────────────────────────────────────────────────────────┘
```

### Dependency Rule

> Each layer may only depend on layers **below** it.
> `Activity → Component → Builder/Datastore → Aggregate`

**Activities** never talk to Datastores directly.
**Components** contain all business decisions.
**Builders** hold the only knowledge of jOOQ field names.
**Datastores** hold the only SQL.
**Aggregates** are plain Java records with no Spring/JPA annotations.

---

## Package Structure

```
com.tryon/
├── activity/                  ← A: HTTP handlers (was: controller/)
│   ├── AuthActivity.java
│   ├── DashboardActivity.java
│   ├── TryOnActivity.java
│   ├── UploadActivity.java
│   └── ImageProxyActivity.java
│
├── component/                 ← C: Business logic (was: service/)
│   ├── UserComponent.java
│   ├── GarmentComponent.java
│   ├── TryOnComponent.java
│   ├── EmailComponent.java
│   ├── ImageQualityComponent.java
│   ├── GoogleDriveComponent.java
│   ├── ColabApiComponent.java
│   └── GradioApiComponent.java
│
├── builder/                   ← B: jOOQ Record → Aggregate mappers
│   ├── UserRecordBuilder.java
│   ├── GarmentRecordBuilder.java
│   ├── TryOnJobRecordBuilder.java
│   └── VerificationTokenRecordBuilder.java
│
├── datastore/                 ← D: jOOQ queries (was: repository/)
│   ├── UserDatastore.java
│   ├── GarmentDatastore.java
│   ├── TryOnJobDatastore.java
│   └── VerificationTokenDatastore.java
│
├── aggregate/                 ← A: Immutable domain records (was: entity/)
│   ├── AppUserAggregate.java
│   ├── GarmentAggregate.java
│   ├── TryOnJobAggregate.java
│   └── VerificationTokenAggregate.java
│
├── config/                    ← Spring configuration
│   ├── AsyncConfig.java
│   ├── WebClientConfig.java
│   └── WebMvcConfig.java
│
├── security/                  ← Spring Security hooks
│   ├── SecurityConfig.java
│   ├── CustomOidcUserService.java
│   ├── CustomUserDetailsService.java
│   └── CustomUserDetails.java
│
├── dto/                       ← Inbound / outbound transport objects
│   ├── RegisterRequest.java
│   ├── JobStatusDto.java
│   └── QualityCheckDto.java
│
└── VirtualTryOnApplication.java
```

---

## Layer Responsibilities

### Activity (`activity/`)

- Annotated with `@Controller` or `@RestController`
- Extracts HTTP params, calls one or more **Component** methods
- Selects the view name or builds the `ResponseEntity`
- Contains **no** business logic, **no** SQL, **no** direct Datastore calls

### Component (`component/`)

- Annotated with `@Service`
- Owns all business rules (e.g. "if a FAILED job exists, delete it and retry")
- Handles `@Transactional` boundaries
- Calls **Datastore** methods and works with Aggregates

### Builder (`builder/`)

- Annotated with `@Component`
- Single responsibility: map a raw `org.jooq.Record` to an Aggregate
- Field names here are the single source of truth for column-name strings

### Datastore (`datastore/`)

- Annotated with `@Repository`
- Uses `DSLContext` directly with the jOOQ DSL (`select()`, `insertInto()`, etc.)
- Returns Aggregates by delegating mapping to the corresponding Builder
- Contains **no** business logic

### Aggregate (`aggregate/`)

- Plain `record` types — no Spring, no JPA, no Lombok needed
- Immutable: state transitions return new instances (e.g. `job.asCompleted(...)`)
- Safe to use across threads without defensive copying

---

## Database: jOOQ + Liquibase

### Why jOOQ?

| Feature | JPA/Hibernate | jOOQ |
|---|---|---|
| SQL control | Low (HQL/JPQL) | Full (type-safe DSL) |
| N+1 problem | Common pitfall | No lazy loading — you write the join |
| Complex queries | Difficult | First-class SQL |
| Code generation | Entity classes | DSL + POJO from DB schema |

### Liquibase Changelog Structure

```
src/main/resources/db/changelog/
├── db.changelog-master.xml        ← root: includes all changesets
└── changes/
    ├── 001-initial-schema.xml     ← users, garments, try_on_jobs, verification_tokens
    └── 002-oauth2-authorized-client.xml
```

> **Rule:** New database changes → new numbered changeset file. Never edit applied changesets.

### jOOQ Code Generation

Generated classes land in `target/generated-sources/jooq/`.
Run after Liquibase has applied migrations to a live DB:

```bash
# 1. Start the DB
docker compose up -d postgres

# 2. Run Liquibase migrations (Spring Boot start handles this, or run manually)
mvn liquibase:update

# 3. Generate jOOQ DSL classes
mvn generate-sources -P codegen \
  -Djooq.codegen.url=jdbc:postgresql://localhost:5432/vtryon_db \
  -Djooq.codegen.user=postgres \
  -Djooq.codegen.password=postgres
```

After generation, **optionally** switch Builders from string-based field names to type-safe DSL:

```java
// Before (string-based — works without codegen, used in current code)
record.get("email", String.class)

// After (type-safe — after codegen, recommended for production)
record.get(Tables.USERS.EMAIL)
```

---

## Multi-Environment Config

| File | Purpose | Activate with |
|---|---|---|
| `application.yml` | Shared base — all defaults and env-var bindings | always loaded |
| `application-dev.yml` | Verbose SQL logging, all Actuator endpoints | `SPRING_PROFILES_ACTIVE=dev` |
| `application-prod.yml` | Template caching, restricted Actuator, larger pools | `SPRING_PROFILES_ACTIVE=prod` |

All secrets are read from **environment variables** — never hardcoded:

```yaml
# application.yml
spring:
  datasource:
    password: ${DB_PASSWORD:postgres}   # env var with fallback for dev
```

---

## Docker Setup

### Files

| File | Purpose |
|---|---|
| `Dockerfile` | Multi-stage build: JDK builder + JRE runtime |
| `docker-compose.yml` | Orchestrates postgres, redis, app |
| `.env.example` | Template for secrets — copy to `.env` |

### Quick Start

```bash
# 1. Clone and configure
cp .env.example .env
# Edit .env with your Google, email, and AI credentials

# 2. Build & run all services
docker compose up -d

# 3. Tail logs
docker compose logs -f app

# 4. Stop everything
docker compose down
```

### Port Mapping

| Service | Internal | External (default) |
|---|---|---|
| app | 8080 | 8080 |
| postgres | 5432 | 5432 |
| redis | 6379 | 6379 |

### Image Details

- **Base:** `eclipse-temurin:21-jre-alpine` (~85 MB)
- **User:** Non-root `appuser` for security
- **JVM flags:** Container-aware (`-XX:+UseContainerSupport`), G1GC, 75% max RAM
- **Health:** `/actuator/health` polled at 30s intervals
- **Layered JAR:** Spring Boot layer extraction for faster rebuilds

---

## Developer Workflow

### Local Development (no Docker)

```bash
# Prerequisites: PostgreSQL + Redis running locally

# Run with dev profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Run with Docker Compose (infra only)

```bash
docker compose up -d postgres redis   # only infra
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Adding a Database Change

1. Create `src/main/resources/db/changelog/changes/003-your-change.xml`
2. Include it in `db.changelog-master.xml`
3. Re-run `mvn generate-sources -P codegen` to regenerate jOOQ DSL

### Adding a New Domain Entity (full ACBDA flow)

| Step | File to create |
|---|---|
| 1. Migration | `changes/00N-your-table.xml` |
| 2. Aggregate | `aggregate/YourAggregate.java` |
| 3. Builder | `builder/YourRecordBuilder.java` |
| 4. Datastore | `datastore/YourDatastore.java` |
| 5. Component | `component/YourComponent.java` |
| 6. Activity | `activity/YourActivity.java` |

---

## Key Flows

### User Registration

```
POST /register
  └─ AuthActivity.registerSubmit()
       └─ UserComponent.registerUser()
            ├─ UserDatastore.existsByEmail()     [jOOQ SELECT]
            ├─ UserDatastore.insert()            [jOOQ INSERT RETURNING]
            ├─ VerificationTokenDatastore.createToken()
            └─ EmailComponent.sendVerificationEmail()  [@Async]
```

### Virtual Try-On Pipeline

```
POST /tryon/submit
  └─ TryOnActivity.submitTryOn()
       └─ TryOnComponent.getOrCreateJob()
            ├─ TryOnJobDatastore.findByUserIdAndGarmentId()  [cache check]
            └─ TryOnJobDatastore.insert()                    [new PENDING job]
       └─ TryOnComponent.processJob()  [@Async - vtonExecutor]
            ├─ GoogleDriveComponent.downloadFile()  [person image]
            ├─ GoogleDriveComponent.downloadFile()  [garment image]
            ├─ [aiMode == colab]  → ColabApiComponent.runTryon()
            │  [aiMode == gradio] → GradioApiComponent.runTryon()
            ├─ GoogleDriveComponent.uploadFile()   [result image]
            └─ TryOnJobDatastore.update()           [COMPLETED]

GET /tryon/api/status/{jobId}   ← polled by polling.js
  └─ TryOnActivity.getJobStatus()
       └─ TryOnComponent.findByJobId()
            └─ TryOnJobDatastore.findByJobId()
```

---

*Generated: 2026-07-18 | DressBlender v2.0*
