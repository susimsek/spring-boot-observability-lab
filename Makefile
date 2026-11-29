.PHONY: infra dev prod native-prod down logs clean rewrite-dry-run rewrite-run

PODMAN_COMPOSE = podman compose -f src/main/docker/services.yml --env-file .env

infra:
	$(PODMAN_COMPOSE) up -d

dev:
	set -a && . ./.env && set +a && mvn -Pdev -Dspring-boot.run.profiles=dev spring-boot:run

prod:
	$(PODMAN_COMPOSE) --profile prod up -d

native-prod:
	mvn -Pprod,native -DskipTests native:compile
	set -a && . ./.env && set +a && SPRING_PROFILES_ACTIVE=prod ./target/spring-boot-observability-lab

down:
	$(PODMAN_COMPOSE) --profile prod down

logs:
	$(PODMAN_COMPOSE) --profile prod logs -f

clean:
	mvn clean

rewrite-dry-run:
	mvn -s ~/.m2/settings.xml rewrite:dryRun

rewrite-run:
	mvn -s ~/.m2/settings.xml rewrite:run
