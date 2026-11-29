# AI Agent Guidelines

This repository is a Spring Boot observability sample. Keep changes consistent with the existing Spring Boot configuration model, the project layout, and the Grafana LGTM examples.

## Table of Contents

- [MCP and Documentation](#mcp-and-documentation)
- [Quick Reference](#quick-reference)
- [Project Structure](#project-structure)
- [Code Guidelines](#code-guidelines)
- [Testing and Quality](#testing-and-quality)
- [Observability Guidelines](#observability-guidelines)
- [Native Image](#native-image)
- [Common Mistakes](#common-mistakes)

## MCP and Documentation

- Use Context7 for current Spring Boot, Spring Data, Hibernate, Micrometer, OpenTelemetry, and related library documentation when a change depends on framework behavior.
- Use the GitHub MCP server to inspect the Kitezh repository when the user asks for a Kitezh reference or when checking an established pattern there. Adapt only patterns that fit this application's dependencies and requirements.
- Use Grafana MCP when inspecting or changing a connected Grafana instance. Keep provisioned dashboards and data sources in this repository under `observability/grafana/`.
- Prefer official project documentation for framework behavior. Do not infer a framework API from memory when the current version matters.
- Never add credentials, tokens, or local `.env` contents to source files or documentation.

## Quick Reference

| Task | Command |
| --- | --- |
| Run the development application | `mvn -Pdev spring-boot:run -Dspring-boot.run.profiles=dev` |
| Run unit tests and quality checks | `mvn -Pdev verify` |
| Run Gatling | `mvn -Pdev gatling:test` |
| Check Java formatting | `mvn spotless:check` |
| Apply Java formatting | `mvn spotless:apply` |
| Run SonarCloud analysis | `SONAR_TOKEN=<token> mvn -Pdev,sonar verify sonar:sonar` |
| Preview the Spring Boot upgrade recipe | `mvn -s ~/.m2/settings.xml rewrite:dryRun` |
| Build the native application | `mvn -Pprod,native -DskipTests native:compile` |

The development services require Java 25, Maven, Docker, and Docker Compose v2. Copy `.env.example` to `.env` before running the Compose commands documented in `README.md`.

## Project Structure

- `src/main/java/io/github/susimsek/springbootmonitoring/web/` — REST controllers and API DTOs.
- `src/main/java/io/github/susimsek/springbootmonitoring/client/` — typed outbound HTTP service interfaces.
- `src/main/java/io/github/susimsek/springbootmonitoring/dto/` — application API request and response DTOs.
- `src/main/java/io/github/susimsek/springbootmonitoring/service/` — application and demo logic.
- `src/main/java/io/github/susimsek/springbootmonitoring/repository/` — Spring Data repositories.
- `src/main/java/io/github/susimsek/springbootmonitoring/domain/` — JPA entities.
- `src/main/java/io/github/susimsek/springbootmonitoring/messaging/` — Kafka producer and consumer.
- `src/main/java/io/github/susimsek/springbootmonitoring/config/` — typed properties and focused configuration classes.
- `src/main/resources/config/` — shared, development, and production YAML configuration.
- `src/main/resources/db/changelog/` — Liquibase changelogs.
- `src/main/resources/META-INF/native-image/` — GraalVM reachability metadata.
- `src/main/docker/` — LGTM, production-like service, and SonarQube Compose definitions.
- `observability/grafana/` — provisioned dashboards and Grafana data sources.
- `src/test/java/` — unit tests and Gatling simulations.

Keep the main application class limited to bootstrapping. Put beans in focused `@Configuration` classes and bind application-owned YAML settings through `ApplicationProperties`.

## Code Guidelines

- Follow the Maven Checkstyle rules and Spotless formatting configured in `pom.xml`. Java formatting uses Google Java Format with the AOSP style.
- Use constructor injection. Prefer Lombok `@RequiredArgsConstructor` for straightforward required-dependency constructors when it keeps the class clearer; do not add Lombok just to shorten trivial code.
- Use Lombok `@Slf4j` instead of declaring an SLF4J `Logger` with `LoggerFactory`.
- Use Lombok `@Getter` and `@Setter` instead of hand-written entity accessors where the domain model needs them. Keep JPA's no-args constructor accessible to Hibernate, avoid `@Data` on entities, and do not add setters to fields that are intentionally immutable.
- Follow the Kitezh-style JPA model: use `@MappedSuperclass` auditing for timestamps, enable it in a focused configuration class, and keep `@SequenceGenerator` allocation settings aligned with Liquibase sequences.
- Keep outbound client interfaces separate from the application's REST controllers. Keep upstream payload types provider/domain-specific; use a separate API response DTO when the application's public response should not be coupled to the upstream contract.
- Do not use `@Value`. Bind application settings with `@ConfigurationProperties` (`ApplicationProperties` for `app.*`) and use Spring Boot's typed configuration properties for framework settings.
- Use Spring Boot's typed configuration for framework settings, including Redis/Kafka connection details and HTTP Service Client groups under `spring.http.serviceclient.*`. Do not manually build `HttpServiceProxyFactory` proxies when Boot's `@ImportHttpServices` can register the client.
- Use Spring Boot's Redis and Kafka configuration support, including `DataRedisProperties`, `DataRedisConnectionDetails`, and `KafkaConnectionDetails`, instead of manually reading system properties, environment variables, or the `Environment` for connection settings.
- Keep the development embedded Redis/Kafka services behind `@Profile("dev")`. Let Spring manage startup and shutdown through bean lifecycle methods; avoid `@DependsOn` ordering hacks.
- Use Spring Boot's JCache cache-manager auto-configuration with `spring.cache.*`; do not define a custom Spring `CacheManager` bean or manually create named regions when `spring.cache.cache-names` can do it. Caffeine is the in-memory provider for Spring Cache and Hibernate's JCache second-level cache. Keep its size and TTL together in `app.cache.caffeine`, applied through a `CaffeineConfiguration` bean because `spring.cache.caffeine.spec` does not configure the JCache provider. Keep cache names used by annotations centralized in `config/cache/CacheNames.java`. Redis is only used by the explicit Redis demonstration endpoints; do not make it a cache provider.
- Keep cache names centralized in `config/cache/CacheNames.java`.
- Keep OpenAPI metadata and API group settings in YAML and bind them through `ApplicationProperties`; do not hard-code environment-specific values in configuration annotations.
- When a change adds reflection-heavy or serialization-sensitive behavior, review its GraalVM implications and update `META-INF/native-image/` metadata as needed.
- Add or update tests for changed behavior. Keep unit tests independent of Docker and external services unless an integration test explicitly requires them.

## Testing and Quality

- Run `mvn -Pdev verify` for unit tests, Checkstyle, Spotless, and JaCoCo reporting.
- Run Gatling separately with `mvn -Pdev gatling:test`; start the application and LGTM first when the run should produce inspectable telemetry.
- Sonar configuration is in `sonar-project.properties` and the `sonar` Maven profile.
- Do not claim an integration, load, or dashboard check passed unless it was actually run against the corresponding service.
- Keep generated build output under `target/`; do not commit reports or local runtime data.

## Observability Guidelines

- Send metrics, traces, and logs through the configured Spring Boot/Micrometer/OpenTelemetry paths. Preserve trace context across HTTP, JDBC, Kafka, Redis, and log events where instrumentation supports it.
- Add or change metric names with their corresponding dashboard queries in mind. Prefer bounded labels such as route templates; never label metrics with IDs, raw paths, or other unbounded values.
- Keep Grafana dashboard JSON and provisioning configuration under `observability/grafana/`.
- Distinguish application telemetry from broker/database server telemetry. This project's dashboards cover the application and its client instrumentation, not full PostgreSQL, Redis, or Kafka server exporters.
- Keep dashboard descriptions accurate when meters are conditional or require traffic before they produce samples.

## Native Image

Native builds use the `prod` and `native` Maven profiles together. The `prod` profile configures Spring AOT for production; `native` enables Hibernate enhancement and GraalVM Native Build Tools. Verify native-specific changes with the native build when the required GraalVM toolchain is available, and maintain the reachability metadata under `src/main/resources/META-INF/native-image/`.

## Common Mistakes

- Do not put bean definitions, OpenAPI metadata, or profile logic in the main application class.
- Do not add `@Value`, raw `System.getProperty`, or manual environment lookups for settings already covered by Spring Boot typed properties or `ApplicationProperties`.
- Do not wire a Redis cache: application caching uses Caffeine in memory.
- Do not add `@DependsOn` to order embedded services; use Spring bean dependencies and lifecycle callbacks.
- Do not assume a configured metric will already have samples. Exercise the relevant endpoint or component before evaluating its dashboard panel.
- Do not expose secrets in examples, logs, screenshots, or commits.
