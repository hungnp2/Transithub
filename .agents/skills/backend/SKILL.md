---
name: backend
description: Project-specific TransitHub backend guidance. Use when Codex edits Java/Spring Boot code, REST APIs, DTOs, JPA entities, services, repositories, configuration, exceptions, logging, Maven dependencies, or backend tests in this repository.
---

# TransitHub Backend

## Existing Stack

- Use Java 21, Spring Boot 3.2.x, Maven, Spring MVC, Spring Data JPA, Flyway, validation, actuator, Redis cache support, Lombok, Springdoc OpenAPI, Jsoup, JUnit 5, AssertJ, and H2 for the current test profile.
- Keep package roots under `com.transithub`.
- Use constructor injection, as the current controllers and services do.
- Prefer Maven wrapper commands from `backend/`: `./mvnw test`, `./mvnw clean compile`, `./mvnw spring-boot:run`.

## Layer Responsibilities

- Controllers: define `/api/v1/...` routes, OpenAPI annotations, request binding, and `ResponseEntity` responses. Keep business logic out of controllers.
- Services: hold transactional business logic, orchestration, normalization, deduplication, and cross-repository operations.
- Repositories: extend `JpaRepository`; add derived query methods or explicit `@Query` where repository-owned query logic is needed.
- Entities: model persistence with JPA annotations, table/column mappings, relationships, timestamps, and optimistic locking where needed.
- DTOs: represent API and ingestion payloads. Existing DTOs are mostly Java records for responses/raw payloads.

## DTO And Entity Separation

- Do not expose JPA entities from new public APIs unless preserving an existing endpoint that already does so.
- Prefer record DTOs for simple immutable request/response shapes.
- Keep entity-to-DTO mapping near the DTO for simple projection, as `TripResponse.fromEntity(...)` does, or in a service when mapping becomes business logic.
- Avoid putting provider-specific raw payload fields on canonical domain entities; keep them in ingestion DTOs/entities such as `RawTripDto` and `ExternalTrip`.

## Validation

- Existing global exception handling supports `MethodArgumentNotValidException`.
- Recommendation: add Jakarta validation annotations to new request DTOs and use `@Valid` on request bodies where input is user-controlled.
- Normalize and validate route/location codes before repository lookup; existing code uppercases location codes and uses alias normalization for search.

## Exceptions

- Use `ResourceNotFoundException` for missing domain resources.
- Let `GlobalExceptionHandler` produce the JSON error shape with `status`, `error`, `message`, `path`, `timestamp`, and optional `fieldErrors`.
- Use `IllegalArgumentException` for bad caller input only when a specific domain exception does not exist.
- Do not leak stack traces or internal exception messages through API responses.

## REST API Conventions

- Use `/api/v1/...` base paths.
- Return `ResponseEntity`.
- Add Springdoc `@Tag`, `@Operation`, and useful `@Parameter` annotations for public endpoints.
- Existing endpoint groups include locations, operators, trips, ingestion, and mock providers.
- Keep examples in `docs/` executable with `curl` when a feature is complete.

## Logging

- Use SLF4J logging, either explicit `LoggerFactory` or Lombok `@Slf4j` following surrounding code.
- Log source/job context for ingestion failures without logging secrets, credentials, or full sensitive payloads.
- Use `warn` for expected client/domain failures and `error` for unexpected failures or failed source ingestion.

## Configuration

- Keep shared settings in `application.yml`; profile-specific settings in `application-local.yml`, `application-docker.yml`, and `application-test.yml`.
- Prefer environment-variable placeholders with safe defaults when adding configurable values.
- Do not add passwords, API keys, tokens, or private URLs to config examples, docs, or skills.
- Add shared beans in `config`, as `RestTemplate`, CORS, and OpenAPI are configured there today.

## Dependency Management

- Add dependencies only to `backend/pom.xml` when the feature needs them.
- Prefer Spring Boot managed dependency versions unless the current project already pins the artifact.
- Keep test-only dependencies scoped as `test`.

## Example

For a new booking endpoint, add a controller method under `booking/controller`, request/response DTO records under `booking/dto`, orchestration in `booking/service`, persistence in existing booking/seat repositories, and tests that cover success plus invalid seat/expired hold cases.
