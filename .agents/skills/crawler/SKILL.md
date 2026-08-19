---
name: crawler
description: Project-specific TransitHub crawler and ingestion guidance. Use when Codex edits Python Playwright scrapers, crawler route/source management, Java ingestion fetchers, raw payload contracts, normalization, deduplication, scheduler behavior, or crawler safety rules.
---

# TransitHub Crawler

## Architecture

- Python crawler entrypoint: `crawldata/web_scraper.py`.
- Python source-specific scrapers: `crawldata/scrapers/vexere_scraper.py`, `redbus_scraper.py`, and `futa_scraper.py`.
- Python route/source config: `crawldata/config/targets.py`.
- Backend ingestion APIs: `backend/src/main/java/com/transithub/ingestion/controller/IngestionController.java`.
- Backend ingestion services: `IngestionService`, `TripNormalizer`, and `DedupService`.
- Backend source fetchers implement `DataSourceFetcher` for `JSON_API`, `REST`, `HTML_SCRAPER`, and `WEB_SCRAPE`.

## Source And Route Management

- Prefer database-managed crawler routes from `GET /api/v1/ingestion/active-routes`.
- Keep `STATIC_SCRAPE_TARGETS` only as a fallback for local/dev operation when the backend route API is unavailable.
- Do not hard-code large route lists in scraper logic when routes are managed by `crawler_route` and `crawler_source_route`.
- Source codes are uppercase identifiers such as `VEXERE`, `REDBUS`, `FUTABUS`, `PROVIDER_A`, and `PROVIDER_B`.
- Backend route metadata lives in `crawler_route`; source-specific route mapping lives in `crawler_source_route`.

## Raw Payload Contract

- Python scrapers should emit objects shaped like `IngestionRawPayloadDto`:
  `sourceTripId`, `operatorName`, `originLocationRaw`, `destinationLocationRaw`, `departureTimeRaw`, `arrivalTimeRaw`, `price`, `vehicleTypeRaw`, `totalSeats`, `rawHtmlPayload`.
- `crawldata/web_scraper.py` writes `crawldata/output/scraped_trips.json` and posts the same list to `/api/v1/ingestion/trigger-raw`.
- Keep source-specific parsing in scraper modules; keep canonical normalization in Java `TripNormalizer`.

## Parsing And Normalization Boundaries

- Scrapers may extract source trip id, operator name, raw origin/destination, raw times, price, vehicle type, seat count, and minimal raw HTML context.
- Do not make scrapers create canonical `Trip`, `Route`, `Location`, `VehicleType`, or `TransportOperator` decisions.
- Use Java ingestion to normalize locations through aliases, map vehicle types, resolve or create operators/routes, convert times to `Asia/Ho_Chi_Minh`, deduplicate, create seats/stop points, record price history, and create trip offers.

## Retry, Error Handling, And Logging

- Current Python scrapers catch per-source exceptions, print warnings, and continue returning collected trips.
- Current Java ingestion catches per-source and per-raw-trip exceptions so one failed source/trip does not stop the whole run.
- Preserve source, route, and source trip id context in logs.
- Do not log secrets, credentials, cookies, authorization headers, or sensitive full payloads.
- Recommendation: add bounded retries/backoff and per-source timeout configuration before increasing crawl volume.

## Rate Limiting And Access Controls

- Do not bypass CAPTCHA, authentication, paywalls, access controls, robots restrictions, or anti-bot protections.
- Do not add stealth plugins, credential reuse, CAPTCHA-solving, or header/cookie spoofing meant to defeat access controls.
- Recommendation: add polite per-source delays, rate limits, and user-agent/contact policy before production crawling.

## Adding A Source

1. Add or reuse a `data_source` row through a new Flyway migration.
2. Add route mappings in `crawler_source_route` if source coverage differs by route.
3. Add a Python scraper module only for source-specific page parsing, or add a Java `DataSourceFetcher` for API/HTML sources handled inside the backend.
4. Emit the existing raw payload contract.
5. Add tests for parsing, normalization, deduplication, and ingestion failure isolation.

## Example

For a new HTML travel source, add a `SOURCE_CODE` data source, build `scrapers/source_code_scraper.py`, add a dispatch branch in `web_scraper.py`, keep canonical vehicle/location mapping in `TripNormalizer`, and test that duplicate `sourceTripId` values update external trip/price history instead of creating duplicate canonical trips.
