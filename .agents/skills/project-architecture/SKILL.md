---
name: project-architecture
description: Project-specific TransitHub architecture guidance. Use when Codex changes repository structure, adds modules or features, updates service boundaries, connects backend/crawler/frontend pieces, or needs to explain how this repository is organized.
---

# TransitHub Project Architecture

## Repository Shape

- Treat this repository as TransitHub, a multi-provider bus search and reservation platform.
- Keep backend work under `backend/`, crawler work under `crawldata/`, implementation docs under `docs/`, and future UI work under `frontend/`.
- The current backend is a Java 21, Spring Boot 3.2.x Maven application rooted at `backend/src/main/java/com/transithub`.
- The current crawler is Python Playwright code rooted at `crawldata/`.
- `frontend/` exists but currently has no source files. Do not invent frontend conventions until source is added.

## Module Responsibilities

- `location`: canonical locations, aliases, search, and location DTOs.
- `operator`: transport operator data and operator listing.
- `route`: origin/destination route entities and repositories.
- `trip`: canonical trips, vehicle types, stop points, trip APIs, and trip DTOs.
- `seat`: seat and seat-hold persistence primitives.
- `booking`: booking and booking-seat persistence primitives.
- `payment`: payment persistence and idempotency lookup primitives.
- `ingestion`: data sources, fetchers, raw DTOs, normalization, deduplication, crawler route metadata, scheduled ingestion, mock providers, and ingestion APIs.
- `common`: shared DTOs and exception handling.
- `config`: Spring configuration such as OpenAPI, CORS, and shared beans.

## Dependency Boundaries

- Prefer feature packages with local `controller`, `service`, `repository`, `entity`, and `dto` subpackages.
- Keep controllers thin: delegate business rules to services and return DTOs rather than building persistence behavior inline.
- Keep repositories as Spring Data JPA interfaces. Add derived queries or explicit `@Query` methods there, not in controllers.
- Keep persistence entities in `entity` packages and API shapes in `dto` packages.
- Let ingestion own provider-specific fetching, normalization, deduplication, price history, crawler source routes, and offer creation.
- Avoid coupling crawler scripts directly to database internals; use backend ingestion endpoints for communication.

## Service Communication

- Backend exposes REST APIs under `/api/v1/...`.
- Python crawler loads active routes from `GET /api/v1/ingestion/active-routes` and posts raw scraped payloads to `POST /api/v1/ingestion/trigger-raw`.
- Mock provider endpoints live in backend under `/api/v1/mock/...` and support ingestion tests and local verification.
- Redis and MySQL are provided by `docker-compose.yml`; backend profile-specific configuration lives in `backend/src/main/resources/application-*.yml`.

## Adding Modules Or Features

1. Add code inside the nearest feature package when the concept already exists.
2. Create a new feature package only for a new domain concept with its own controller/service/repository/entity or DTO responsibilities.
3. Add DTOs for request/response payloads instead of exposing JPA entities from new APIs.
4. Add Flyway migrations for schema changes and keep JPA mappings synchronized.
5. Add focused tests under `backend/src/test/java/com/transithub/...`.
6. Update or add a milestone document in `docs/` with endpoints, request/response shape, example `curl`, tests, and maintenance notes when a feature is completed.

## Important Constraints

- Do not install these project skills globally; they belong under `.agents/skills`.
- Do not add secrets, credentials, private URLs, local absolute paths, or machine-specific values to project documentation or skills.
- Do not treat `frontend/` as implemented until files exist there.
- Do not present SQL Server as the current database engine; the checked-in Maven, Docker, profile, migration, and docs currently use MySQL.

## Example

When adding a search feature, prefer:

- `trip/controller` for `/api/v1/trips/search`.
- `trip/dto` for request or response records.
- `trip/repository` for query methods or specifications.
- `trip/service` if ranking, filtering, or orchestration logic becomes non-trivial.
- A new Flyway migration only if schema/index changes are needed.
