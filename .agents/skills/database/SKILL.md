---
name: database
description: Project-specific TransitHub database guidance. Use when Codex changes Flyway migrations, JPA mappings, repositories, schema docs, seed data, indexes, constraints, or persistence behavior for this repository.
---

# TransitHub Database

## Current Database Reality

- The checked-in project currently uses MySQL, not SQL Server.
- Evidence: `docker-compose.yml` uses `mysql:8.0`, `pom.xml` includes `flyway-mysql` and `mysql-connector-j`, application profiles use `jdbc:mysql`, and migrations use MySQL DDL such as `AUTO_INCREMENT`, `ENGINE=InnoDB`, `utf8mb4`, and `INSERT IGNORE`.
- Do not write SQL Server-specific DDL unless the task explicitly migrates the project and also updates dependencies, Docker, profiles, migrations, and docs.

## Relevant Paths

- Flyway migrations: `backend/src/main/resources/db/migration/`
- Runtime profiles: `backend/src/main/resources/application.yml`, `application-local.yml`, `application-docker.yml`
- Test profile: `backend/src/test/resources/application-test.yml`
- JPA entities: `backend/src/main/java/com/transithub/**/entity/`
- Repositories: `backend/src/main/java/com/transithub/**/repository/`
- Schema docs: `docs/A2_db_schema_and_migrations.md`

## Flyway Rules

- Never modify an already-applied Flyway migration. Create the next `V<N>__descriptive_name.sql` migration instead.
- Keep migration names descriptive and lowercase with underscores after the version prefix.
- Keep JPA entity mappings synchronized with schema changes in the same task.
- Add or update tests when schema changes affect repositories, ingestion, booking, seats, payments, or API responses.
- Update `docs/` with schema, verification command, and maintenance notes after completing a database-backed feature.

## Naming And Types

- Existing tables use singular snake_case names: `location`, `route`, `trip`, `seat`, `booking`, `payment`, `external_trip`, `crawler_route`.
- Columns use snake_case.
- Most primary keys are `id BIGINT AUTO_INCREMENT PRIMARY KEY`; some lookup tables use business keys, such as `vehicle_type.code`.
- Domain/business identifiers are explicit columns such as `location.code`, `transport_operator.operator_code`, `trip.trip_id`, `data_source.code`, and `booking.booking_code`.
- Monetary values use `DECIMAL(18,2)`.
- Timestamps use `DATETIME(6)` in migrations and `OffsetDateTime` in JPA entities.
- Booleans are represented as `TINYINT(1)` in migrations and `Boolean` in entities.

## Constraints And Indexes

- Name foreign keys with `FK_...`.
- Name unique constraints with `UQ_...`.
- Name indexes with `IX_...`.
- Add unique constraints for natural uniqueness, such as routes by origin/destination and external trips by source/source trip id.
- Add indexes for high-volume lookup patterns, especially route/departure searches, seat state lookups, hold expiry scans, and price history reads.

## created_at And updated_at

- Existing core tables usually include `created_at`.
- Mutable core tables usually include `updated_at`.
- Join tables and append-only/history tables may omit `updated_at`.
- JPA entities use `@CreationTimestamp` and `@UpdateTimestamp` when timestamp columns are mapped.
- Recommendation: keep `created_at` on all new business tables and add `updated_at` when rows can be modified after insertion.

## Schema Change Workflow

1. Inspect existing migrations and entities before editing.
2. Add a new migration for schema changes.
3. Update or add entities, repositories, and DTO mapping.
4. Add repository/integration tests for new constraints, indexes, or relationships.
5. Run `cd backend` then `./mvnw test`.
6. Document the change under `docs/` when a feature is complete.

## Example

When adding a new searchable trip field, add the column in a new Flyway migration, map it on `Trip`, add the repository/specification query support, add an index if it is queried frequently, and test both persistence and API response behavior.
