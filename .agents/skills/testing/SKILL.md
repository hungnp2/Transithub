---
name: testing
description: Project-specific TransitHub testing guidance. Use when Codex adds or changes backend tests, repository tests, ingestion tests, API tests, database tests, crawler tests, or verification steps for bugs and features in this repository.
---

# TransitHub Testing

## Existing Test Stack

- Backend tests live under `backend/src/test/java/com/transithub`.
- Use JUnit 5, Spring Boot Test, Spring Data JPA test slices, AssertJ, and `@ActiveProfiles("test")`.
- The current test profile uses H2 in MySQL compatibility mode, disables Flyway, and excludes Redis auto-configuration.
- Testcontainers dependencies are present, but existing tests do not currently use them.
- Run backend tests with `cd backend` then `./mvnw test`.

## Test Naming And Structure

- Match test packages to production packages where practical.
- Existing names include `TransithubApplicationTests`, `LocationRepositoryTest`, and `IngestionPipelineTest`.
- Use descriptive test method names; current tests use both `testX_shouldY` and `@DisplayName`.
- Prefer AssertJ assertions.

## Unit Testing

- Add unit tests for pure or mostly pure logic such as normalization, slug generation, dedup decisions, price handling, seat code generation, ranking, and validation helpers.
- Mock repositories or collaborators when the behavior under test is service logic rather than persistence.
- Keep provider parsing tests focused on raw payload extraction, not canonical trip creation.

## Repository And Database Testing

- Use `@DataJpaTest` for repository behavior and entity mappings.
- Test unique constraints, derived query methods, custom `@Query` methods, cascades, timestamps, and optimistic locking where relevant.
- Recommendation: use Testcontainers for migration and database-specific behavior when testing Flyway migrations, MySQL DDL, indexes, locking, or SQL dialect differences. H2 is not enough for those cases.

## Integration Testing

- Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` for workflows that need the application context and local HTTP endpoints, as ingestion tests do.
- Seed only the data needed for the scenario in `@BeforeEach` or test fixtures.
- Cover failure isolation for ingestion: one bad source or raw trip should not stop processing all other sources/trips.
- For APIs, test HTTP status, response DTO shape, and error response body.

## Crawler Testing

- Test source-specific scraper parsing separately from backend normalization.
- Use saved minimal HTML fixtures for parser tests when possible.
- Do not rely on live external websites for deterministic automated tests.
- Test `targets.py` behavior for database-backed route loading and static fallback separately.

## What To Test For Changes

- New endpoint: success response, invalid input, not found/domain failure, DTO shape, and docs `curl` if feature-complete.
- New service behavior: happy path, boundary cases, and collaborator failure path.
- New repository method: persistence setup plus exact query expectation.
- New migration: entity mapping compatibility and important constraints/indexes.
- Bug fix: regression test that fails before the fix and passes after it.
- Ingestion/crawler change: source parsing, raw payload contract, normalization, deduplication, and error isolation.

## Example

When adding seat hold behavior, include tests for holding an available seat, rejecting held/booked seats, expiring holds, concurrent attempts using optimistic locking on `Seat.version`, and API error response shape for invalid seat codes.
