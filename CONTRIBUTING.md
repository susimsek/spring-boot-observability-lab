# Contributing

Thanks for helping improve Spring Boot Observability Lab. Keep contributions focused, consistent with the existing project structure, and easy to verify locally.

## Before You Start

- Use Java 25 and Maven.
- Copy `.env.example` to `.env` if you need to run the Compose services.
- Read `README.md` for the application profiles, service setup, dashboards, and performance test instructions.
- Read `AGENTS.md` for repository-specific implementation and observability conventions.

## Development Workflow

Run the development application with:

```bash
mvn -Pdev spring-boot:run -Dspring-boot.run.profiles=dev
```

Run unit tests and the configured quality checks with:

```bash
mvn -Pdev verify
```

Run Gatling separately. Start the application and LGTM stack first if you want the generated application telemetry to appear in Grafana:

```bash
mvn -Pdev gatling:test
```

## Code and Documentation

- Follow Checkstyle and Spotless; format Java changes with `mvn spotless:apply`.
- Add or update tests when behavior changes. Keep ordinary unit tests independent from Docker and external services.
- Update the relevant dashboard when a metric or telemetry behavior changes.
- Keep configuration in YAML and typed configuration properties. Follow `AGENTS.md` for cache, Redis/Kafka, tracing, and native-image conventions.
- Write project documentation in English and keep commands and configuration examples aligned with the checked-in files.
- Do not commit secrets, local `.env` files, generated reports, or runtime data.

## Before Submitting

Review the changed files, run the applicable verification commands, and include a concise description of the change and the checks performed. For performance or observability changes, state which local services and workload were used to verify the result.
