# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project information

This project is designed to showcase different concepts of spring boot, port and adapters, testcontainers and acceptance testing using cucumber.
Different technologies (like a database, a keycloak as idp, etc.) will be added step by step.

The goal is to design an application that leverages springboot's slice test for increased testability as well as integrating testcontainers for testing and development purposes. Furthermore, this project should demonstrate how to implement different type of tests like unit, integration, e2e and acceptance tests.

## Domain language

Use these terms in code, tests and database names:

- **Article**: the abstract item, such as "banana", regardless of brand. Recipes refer to articles, because any banana will do.
- **Product**: the concrete item, such as a banana of a certain brand, with its own nutrition values. Records of what was eaten refer to products.
- Articles and products are linked n-m: an article can be fulfilled by many products, and a product can fulfil many articles.

`Article` owns the link and holds the IDs of its products. Do not use "item" for new domain concepts.

## Project structure

This project keeps business logic and infrastructure code separated by adopting the ports and adapters architecture.

```text
de.nikdev.foodtracker
├── domain
│   ├── core             Article, Product and their repository ports
│   └── <function>       model, use cases and ports of one function, e.g. recipe
├── adapter
│   ├── in/web           one subpackage per function
│   └── out/persistence  one subpackage per function
└── config               Spring configuration, e.g. registering use cases as beans
```

- `domain` contains all business logic, including use cases and ports. It may use only itself and the JDK, so no `adapter`, `config`, Spring or other libraries. Use cases are registered as beans in `config`, and transactions are handled outside `domain`.
- `domain.core` contains only what several functions need. It must not depend on any function. Data and logic of a single function, such as recipe steps, stay in that function's package.
- Functions may use `core`, but not each other. If a function needs data from another one, it defines its own port.
- `adapter` contains the code that connects to the outside: `in` calls the use cases, `out` implements the ports. They do not use each other.

`ArchitectureTest` enforces these rules. When a rule changes, change the test and this section together.

## Commands

Use the Maven wrapper; Java 25 is required. Docker must be running for tests and local runs.

Run all tests with `./mvnw test`.

Start the app locally in one of two ways. Plain `spring-boot:run` without a profile has no datasource and fails.

- **Persistent data:** `docker compose up -d --wait`, then `./mvnw spring-boot:run -Dspring-boot.run.profiles=env_dev-compose`. `docker compose down` keeps the data; `docker compose down -v` deletes it.
- **Fixed data:** `./mvnw spring-boot:test-run` starts a throwaway Testcontainers database with the same data every time. It activates the `env_dev-testcontainers` profile itself.

Profiles prefixed with `env_` contain only environment-specific configuration, such as connections. Configuration of application behavior belongs in separate profiles without that prefix.

## Test data

- `src/test/resources/db/devdata`: fixed data for `spring-boot:test-run`, loaded by Flyway only in the `env_dev-testcontainers` profile. `DevDataTest` checks that it still fits the schema.
- `src/test/resources/sql/<feature>`: rows that must already exist for a test case, attached with `@Sql` to the class or method.
- Builders such as `ProductTestBuilder`: objects the test creates itself.
- Tests start with an empty schema. `@DataJdbcTest` rolls back after each test; `@SpringBootTest` does not, so such tests need `@Transactional` or their own cleanup.

## Architecture

- Spring Boot 4 splits starters by technology: this project uses `spring-boot-starter-webmvc` and the matching `spring-boot-starter-webmvc-test`, not the Boot 3 `spring-boot-starter-web` / `spring-boot-starter-test`. When adding a technology, add its matching `-test` starter too. Many test and auto-configuration classes also moved packages, so Boot 3 imports may not compile.
- The empty `<license>`, `<developers>`, etc. elements in `pom.xml` are intentional: they stop those values being inherited from the Spring Boot parent POM.
- The domain assigns UUIDs, and Spring Data JDBC's `save()` treats a non-null ID as an existing row and issues an `UPDATE`. Persistence adapters must create rows with `JdbcAggregateOperations.insert(...)`.
- The `created_at` and `updated_at` columns of `products` and `articles` are filled by database defaults and not mapped in Java. A trigger per table refreshes `updated_at` on every update, so code never sets it. A new table with `updated_at` needs its own trigger using `set_updated_at()`. `article_products` has only `created_at`, as its rows are never updated.
- Flyway migrations are in `src/main/resources/db/migration/foodtracker`. A profile that sets `spring.flyway.locations` replaces the default, so it must list this folder too.
