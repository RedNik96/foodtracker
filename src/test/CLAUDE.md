## Test data

- `src/test/resources/db/devdata`: fixed data for `spring-boot:test-run`, loaded by Flyway only in the `env_dev-testcontainers` profile. `DevDataTest` checks that it still fits the schema.
- `src/test/resources/sql/<feature>`: rows that must already exist for a test case, attached with `@Sql` to the class or method.
- Builders such as `ProductTestBuilder`: objects the test creates itself.
- Tests start with an empty schema. `@DataJdbcTest` rolls back after each test; `@SpringBootTest` does not, so such tests need `@Transactional` or their own cleanup.
