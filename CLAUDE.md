# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## project information

This project is designed to showcase different concepts of spring boot, port and adapters, testcontainers and acceptance testing using cucumber.
Different technologies (like a database, a keycloak as idp, etc.) will be added step by step.

The goal is to design an application that leverages springboots slice test for increased testability aswell as integrating testcontainers for testing and development purposes. Furthermore, this project should demonstrate how to implement differen type of tests like unit, integration, e2e and acceptance tests.

## Commands

Use the Maven wrapper; Java 25 is required. Docker must be running for tests and local runs, because Testcontainers provides Postgres.

Run all tests with `./mvnw test`.

Start the app locally with `./mvnw spring-boot:test-run`. Plain `spring-boot:run` has no datasource and fails. The dev database is discarded on shutdown.

## Architecture

- Spring Boot 4 splits starters by technology: this project uses `spring-boot-starter-webmvc` and the matching `spring-boot-starter-webmvc-test`, not the Boot 3 `spring-boot-starter-web` / `spring-boot-starter-test`. When adding a technology, add its matching `-test` starter too. Many test and auto-configuration classes also moved packages, so Boot 3 imports may not compile.
- The empty `<license>`, `<developers>`, etc. elements in `pom.xml` are intentional: they stop those values being inherited from the Spring Boot parent POM.
- The domain assigns UUIDs, and Spring Data JDBC's `save()` treats a non-null ID as an existing row and issues an `UPDATE`. Persistence adapters must create rows with `JdbcAggregateOperations.insert(...)`.
- `items.created_at` and `items.updated_at` are filled by database defaults and not mapped in Java. Nothing refreshes `updated_at` yet, so code that adds updates must set it.
