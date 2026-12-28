# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## project information

This project is designed to showcase different concepts of spring boot, port and adapters, testcontainers and acceptance testing using cucumber.
Different technologies (like a database, a keycloak as idp, etc.) will be added step by step.

The goal is to design an application that leverages springboots slice test for increased testability aswell as integrating testcontainers for testing and development purposes. Furthermore, this project should demonstrate how to implement differen type of tests like unit, integration, e2e and acceptance tests.

## Commands

Use the Maven wrapper; Java 25 is required.

```bash
./mvnw spring-boot:run                                        # run the app (port 8080)
./mvnw clean package                                          # compile, test, build jar in target/
./mvnw test                                                   # all tests
./mvnw test -Dtest=FoodtrackerApplicationTests                # single test class
./mvnw test -Dtest=FoodtrackerApplicationTests#contextLoads   # single test method
```

No linter or formatter is configured.

## Architecture

Freshly generated Spring Boot 4.2 project (Spring MVC, servlet stack). It currently contains only the application class and a context-load test: there are no controllers, domain model, persistence or security yet. Update this section once real structure exists.

- Base package is `de.nikdev.foodtracker`. New code must live beneath it to be picked up by component scanning.
- Configuration is in `src/main/resources/application.yaml` (YAML, not `.properties`).
- Spring Boot 4 splits starters by technology: this project uses `spring-boot-starter-webmvc` and the matching `spring-boot-starter-webmvc-test`, not the Boot 3 `spring-boot-starter-web` / `spring-boot-starter-test`. When adding a technology, add its matching `-test` starter too. Many test and auto-configuration classes also moved packages, so Boot 3 imports may not compile.
- The empty `<license>`, `<developers>`, etc. elements in `pom.xml` are intentional: they stop those values being inherited from the Spring Boot parent POM.
