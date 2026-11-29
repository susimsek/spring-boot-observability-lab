[![GitHub Stars](https://img.shields.io/github/stars/susimsek/spring-boot-observability-lab?style=flat&logo=github)](https://github.com/susimsek/spring-boot-observability-lab/stargazers)
[![Last Commit](https://img.shields.io/github/last-commit/susimsek/spring-boot-observability-lab?style=flat)](https://github.com/susimsek/spring-boot-observability-lab/commits/main)
[![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot/)
[![Maven](https://img.shields.io/badge/Maven-3.9%2B-C71A36?logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![GraalVM](https://img.shields.io/badge/GraalVM-Native%20Image-FF6600?logo=graalvm&logoColor=white)](https://www.graalvm.org/)
[![Docker Compose](https://img.shields.io/badge/Docker%20Compose-Services-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/compose/)
[![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-Traces%20%26%20Logs-000000?logo=opentelemetry&logoColor=white)](https://opentelemetry.io/)
[![Prometheus](https://img.shields.io/badge/Prometheus-Metrics-E6522C?logo=prometheus&logoColor=white)](https://prometheus.io/)
[![Grafana LGTM](https://img.shields.io/badge/Grafana-LGTM-F46800?logo=grafana&logoColor=white)](https://grafana.com/oss/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Messaging-231F20?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Caffeine](https://img.shields.io/badge/Caffeine-In--Memory%20Cache-6D4C41)](https://github.com/ben-manes/caffeine)

# Spring Boot Observability Lab

A Spring Boot 4.2 and Java 25 sample application for exploring metrics, traces, logs, persistence, in-memory caching, Redis, Kafka, and Grafana LGTM in one local environment.

The `dev` profile uses H2 and starts embedded Redis and Kafka in the application process. Docker Compose runs Grafana LGTM and the production-like PostgreSQL, Redis, and Kafka services.

## Table of Contents

- [Features](#features)
- [Requirements](#requirements)
- [Project Layout](#project-layout)
- [Configuration](#configuration)
- [Run Locally](#run-locally)
- [Configuration and Profiles](#configuration-and-profiles)
- [API Quick Overview](#api-quick-overview)
- [Observability](#observability)
- [Build](#build)
- [Performance Tests](#performance-tests)
- [Code Quality](#code-quality)
- [GraalVM Native Image](#graalvm-native-image)
- [Docker Compose Support](#docker-compose-support)
- [Spring Boot Upgrades](#spring-boot-upgrades)

## Features

- Spring MVC REST APIs with grouped OpenAPI documentation.
- Spring Data JPA, Hibernate, Liquibase, H2 for development, and PostgreSQL for the production-like profile.
- PostgreSQL-style sequence IDs and Spring Data JPA created/updated timestamp auditing.
- In-memory Caffeine caching for Spring Cache and Hibernate's second-level cache.
- Embedded Redis and Kafka in development; Compose-managed Redis and Kafka in the production-like profile.
- Micrometer metrics exported to Prometheus and OTLP.
- OpenTelemetry traces and logs exported over OTLP/HTTP to Grafana LGTM.
- HTTP, JDBC, Kafka, and Redis tracing demonstrations, plus custom application observations.
- One provisioned Grafana dashboard with service health, application metrics, dependencies, logs, and traces grouped into sections.
- Gatling Java simulations with configurable load and latency/error assertions.
- Checkstyle, Spotless, JaCoCo, Sonar, OpenRewrite, and GraalVM native-image build configuration.

## Requirements

- Java 25
- Maven 3.9 or later
- Docker Engine or Docker Desktop with the Docker Compose v2 plugin

## Project Layout

```text
observability/grafana/                 Grafana dashboards and provisioning
src/main/docker/                       LGTM, PostgreSQL, Redis, Kafka, and SonarQube Compose files
src/main/java/.../config/              Application, cache, dev services, HTTP, Kafka, OpenAPI, and telemetry configuration
src/main/java/.../client/              Typed outbound HTTP service interfaces
src/main/java/.../web/                 REST controllers
src/main/java/.../service/             Application and demo services
src/main/java/.../repository/          Spring Data repositories
src/main/java/.../messaging/           Kafka publisher and consumer
src/main/java/.../dto/                 Application API request and response DTOs
src/main/java/.../domain/              JPA entities and auditing base classes
src/main/resources/config/             Shared and profile-specific YAML configuration
src/main/resources/db/changelog/       Liquibase changelog files
src/main/resources/META-INF/native-image/ GraalVM reachability metadata
src/test/java/                         Unit tests and Gatling simulations
```

`ApplicationProperties` binds shared `app.*` settings from YAML. Cache names are centralized in `config/cache/CacheNames.java`. Keep the application entry point focused on starting Spring; put beans and application configuration in dedicated configuration classes.

## Configuration

Shared settings live in `src/main/resources/config/application.yml`. Profile-specific settings are in `application-dev.yml` and `application-prod.yml` in the same directory. The `dev` Maven profile is active by default.

Use Spring Boot's typed configuration properties for framework settings such as `spring.data.redis.*`, `spring.kafka.*`, and named HTTP service clients under `spring.http.serviceclient.*`. Use `ApplicationProperties` for application-owned `app.*` settings. Environment variables can override Compose ports and production-like service connections; local defaults are listed in `.env.example`.

The development H2 database runs in PostgreSQL compatibility mode. Purchase order IDs come from the Liquibase-managed `purchase_order_seq`; `DateAuditingEntity` fills `created_at` and `updated_at` through Spring Data JPA auditing.

Spring Boot auto-configures the JCache-backed Spring `CacheManager` and creates the named caches from `spring.cache.cache-names`; Caffeine is selected through `spring.cache.jcache.provider`. The Caffeine JCache configuration bean applies the shared size and TTL from `app.cache.caffeine`; Hibernate receives Boot's same cache manager. Cache names used by annotations are centralized in `config/cache/CacheNames.java`. Redis is used for explicit Redis demo commands and is not the application's cache provider.

## Run Locally

Copy the environment template, start LGTM, and run the application with the development profile:

```bash
cp .env.example .env
docker compose -f src/main/docker/services.yml --env-file .env up -d
mvn -Pdev spring-boot:run -Dspring-boot.run.profiles=dev
```

The application is available at <http://localhost:8080> and Grafana at <http://localhost:3000>. The LGTM image includes Grafana, Prometheus, Loki, Tempo, Pyroscope, and an OpenTelemetry Collector. The application sends OTLP/HTTP data to `localhost:4318`. The default local Grafana credentials are `admin` / `admin`.

The Grafana dashboard and data sources are provisioned from `observability/grafana/`. LGTM data is stored in the `lgtm-data` volume. Stop the stack with:

```bash
docker compose -f src/main/docker/services.yml --env-file .env down
```

Add `-v` to remove the persisted LGTM data as well.

## Configuration and Profiles

The `prod` Compose profile starts PostgreSQL, Redis, and Kafka alongside LGTM. Build and run the application with the production and native Maven profiles:

```bash
docker compose -f src/main/docker/services.yml --env-file .env --profile prod up -d
mvn -Pprod,native -DskipTests native:compile
set -a && . ./.env && set +a && SPRING_PROFILES_ACTIVE=prod ./target/spring-boot-observability-lab
```

The application listens on `http://localhost:8080`. Database and broker data volumes are commented out by default; to persist their data, uncomment both the service mount and its matching top-level volume in `src/main/docker/services.yml`. The `native` Maven profile enables Hibernate bytecode enhancement and GraalVM Native Build Tools. Reachability metadata for Caffeine, Hibernate JCache, and Liquibase is under `src/main/resources/META-INF/native-image/`.

Override host ports and local credentials in `.env`. Host application connection settings can be overridden with the corresponding Spring environment variables, such as `POSTGRES_URL`, `REDIS_HOST`, `REDIS_PORT`, and `KAFKA_BOOTSTRAP_SERVERS`. Stop the services with:

```bash
docker compose -f src/main/docker/services.yml --env-file .env --profile prod down
```

## API Quick Overview

| Endpoint | Demonstration |
| --- | --- |
| `GET /actuator/health` | Application and dependency health |
| `GET /actuator/metrics` | Micrometer meter catalog |
| `GET /actuator/prometheus` | Prometheus-formatted JVM and application metrics |
| `GET /swagger-ui.html` | Swagger UI |
| `GET /v3/api-docs` | OpenAPI document |
| `GET /v3/api-docs/orders-api` | Grouped orders API document |
| `GET /v3/api-docs/demo-api` | Grouped observability demo document |
| `GET /api/v1/orders` | List orders from H2 or PostgreSQL |
| `POST /api/v1/orders` | Create an order and emit application metrics and traces |
| `POST /api/v1/orders/{id}/publish` | Publish an order event and observe Kafka producer/consumer telemetry |
| `GET /api/v1/demo/upstream/{id}` | Call an external REST API through a Spring HTTP Interface |
| `GET /api/v1/demo/cache/{key}` | Exercise in-memory Caffeine cache hits and misses |
| `PUT /api/v1/demo/redis/{key}` | Issue a Redis `SET` command and create a trace span |
| `GET /api/v1/demo/redis/{key}` | Issue a Redis `GET` command and create a trace span |
| `GET /api/v1/demo/work?delayMs=...` | Emit a custom Micrometer observation and histogram |
| `GET /api/v1/demo/failure` | Generate a controlled error log and trace |

Create a sample order with:

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"sku":"observability-demo","quantity":2,"unitPrice":21.25}'
```

You can also send the requests in `requests.http` with the VS Code REST Client extension.

## Observability

The **Spring Boot Observability** dashboard groups service health, metric inventory, HTTP/application metrics, JVM/runtime metrics, database/cache/Redis metrics, Kafka, application operations, and logs/traces into collapsible sections.

Actuator provides the runtime meter catalog at `GET /actuator/metrics`; Prometheus exposes the exported metric series at `GET /actuator/prometheus`. The exact set of active metrics depends on which instrumented components have recorded measurements. The dashboard covers application metrics; it does not provide server-side PostgreSQL, Redis, or Kafka broker metrics.

Traces include Spring HTTP server/client spans, JDBC spans from `opentelemetry-jdbc`, Kafka producer/consumer spans, and Redis command spans. Caffeine cache operations are in-process and do not generate Redis spans. Logs and traces carry service and trace context so related signals can be correlated. Metrics are sent to Prometheus/OTLP, traces to Tempo, and application logs to Loki through the LGTM OpenTelemetry Collector. OTLP/HTTP uses port `4318`; OTLP/gRPC uses port `4317`.

The configuration enables histograms for HTTP, Hikari, repository, JVM GC, and selected custom observations. Grafana panels convert exported millisecond series to seconds where appropriate. Spring Cache statistics, Hibernate statistics, and Tomcat MBean metrics are enabled for the relevant panels.

## Build

Build the development application package with:

```bash
mvn -Pdev package
```

Run the full verification lifecycle with:

```bash
mvn -Pdev verify
```

The verification lifecycle runs the unit tests and configured quality checks, and writes reports under `target/`.

## Performance Tests

Gatling Java simulations live under `src/test/java/io/github/susimsek/springbootmonitoring/gatling/` and are run separately from `verify`. Start LGTM and the development application first:

```bash
docker compose -f src/main/docker/services.yml --env-file .env up -d
mvn -Pdev spring-boot:run -Dspring-boot.run.profiles=dev
```

Then run the simulation from another terminal:

```bash
mvn -Pdev gatling:test -Dusers=5 -DwriteUsers=1 -DrampSeconds=10 -DdurationSeconds=30
```

The default workload uses four read users for readiness, Caffeine lookups, order listing, and timed work; one write user creates orders and publishes Kafka events. Default global assertions allow at most 1% failed requests, a 2-second p95, and a 3-second p99. The simulation also checks p95 for readiness, order creation, and event publishing.

The target URL and workload can be configured with Maven system properties: `httpBaseUrl`, `httpHost`, `httpPort`, `users`, `readUsers`, `writeUsers`, `rampSeconds`, `durationSeconds`, `pauseMillis`, `maxFailurePercentage`, `maxP95ResponseTimeMillis`, and `maxP99ResponseTimeMillis`. Order creation writes test data to H2; the development database is reset when the application stops.

Gatling's HTML report is written to `target/gatling/`. Load-generated application metrics, traces, and logs flow to LGTM as usual and can be inspected in the dashboards during the test window. Gatling's own virtual-user and response-time reports remain in its HTML output; this project does not export Gatling statistics to OTLP.

## Code Quality

The verification lifecycle runs JUnit, Checkstyle, and Spotless, and creates a JaCoCo XML coverage report. The unit tests do not require Docker or a full Spring application context. They cover Caffeine and Hibernate JCache configuration, cache metric registration, request validation, controller responses, order persistence interactions, custom observations, and Kafka publishing failure/latency metrics. They do not constitute integration tests for H2, Redis, Kafka, Actuator HTTP endpoints, or Grafana LGTM.

### Checkstyle and Spotless

```bash
mvn -Pdev checkstyle:check
mvn -Pdev spotless:check
```

Apply the configured formatting with:

```bash
mvn -Pdev spotless:apply
```

### SonarCloud

For SonarCloud analysis, provide `SONAR_TOKEN` and run:

```bash
SONAR_TOKEN=<token> mvn -Pdev,sonar verify sonar:sonar
```

### Local SonarQube

Start the Docker Compose service and set the server URL:

```bash
docker compose -f src/main/docker/sonar.yml up -d
mvn -Pdev,sonar verify sonar:sonar -Dsonar.host.url=http://localhost:9000
```

`sonar-project.properties` configures source and test paths, test reports, JaCoCo coverage, and Checkstyle results.

## GraalVM Native Image

Build the production-profile native executable with GraalVM Native Image installed:

```bash
mvn -Pprod,native -DskipTests native:compile
```

The executable is written to `target/spring-boot-observability-lab`. The `prod` profile enables Spring AOT processing; the `native` profile applies Hibernate enhancement and GraalVM Native Build Tools. Reachability metadata for Caffeine, Hibernate JCache, and Liquibase is maintained under `src/main/resources/META-INF/native-image/`.

## Docker Compose Support

Compose files under `src/main/docker/` provide the local LGTM stack, production-like dependencies, and a local SonarQube service. The `services.yml` file starts LGTM by default; PostgreSQL, Redis, and Kafka are enabled with the `prod` profile. Dependency data volumes are disabled by default and can be enabled by uncommenting the matching service mounts and top-level volume declarations.

Start the production-like services with:

```bash
docker compose -f src/main/docker/services.yml --env-file .env --profile prod up -d
```

Stop them with:

```bash
docker compose -f src/main/docker/services.yml --env-file .env --profile prod down
```

## Spring Boot Upgrades

The OpenRewrite recipe in `rewrite.yml` updates the Spring Boot parent version. Preview the changes before applying them:

```bash
mvn -s ~/.m2/settings.xml rewrite:dryRun
mvn -s ~/.m2/settings.xml rewrite:run
```

The recipe currently sets `spring-boot-starter-parent` to `4.2.0`. Java 25 is within the supported range listed in the [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html).
