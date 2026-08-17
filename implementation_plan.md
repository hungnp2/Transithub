# Implementation Plan - TransitHub Multi-provider Bus Search & Reservation Platform

TransitHub là nền tảng tìm kiếm, so sánh và đặt vé xe khách theo mô hình multi-provider (Java 21 + Spring Boot 3.x, React + Vite + TS, SQL Server, Redis, Docker).

Dưới đây là kế hoạch triển khai chi tiết từng giai đoạn, đồng thời quy định quy chuẩn **Tự động ghi lại tài liệu (.md) kèm `curl` cho từng chức năng ngay khi hoàn thành** theo yêu cầu của bạn.

---

## User Review Required

> [!IMPORTANT]
> **Quy chuẩn lưu trữ Tài liệu & Maintenance (Bắt buộc sau mỗi Chức năng):**
> Mỗi khi triển khai xong 1 chức năng (dù là Backend hay Frontend), một file tài liệu chi tiết `.md` sẽ được lưu vào thư mục `docs/` (ví dụ: `docs/A1_backend_skeleton.md`, `docs/C1_search_api.md`, ...).
> File tài liệu này sẽ chứa:
> 1. **Mô tả chức năng & Kiến trúc**
> 2. **Danh sách API / Endpoint & Request/Response Schema**
> 3. **Lệnh `curl` đầy đủ mẫu (executable)** để test ngay lập tức trên Terminal
> 4. **Hướng dẫn Kiểm thử (Unit/Integration Test)** & **Ghi chú Maintenance / Edge Cases**

---

## Proposed Changes

### Structure & Directory Blueprint

Các thư mục chính trong workspace `/Users/mac/2026/Dự án`:
- [NEW] [`backend/`](file:///Users/mac/2026/Dự%20án/backend): Spring Boot 3.x Java 21 app
- [NEW] [`frontend/`](file:///Users/mac/2026/Dự%20án/frontend): React + Vite + TS + Tailwind App
- [NEW] [`crawldata/`](file:///Users/mac/2026/Dự%20án/crawldata): Python / Java Scripts & Mock Data Sources cho Ingestion Pipeline
- [NEW] [`docs/`](file:///Users/mac/2026/Dự%20án/docs): Nơi lưu trữ toàn bộ file tài liệu `.md` kèm `curl` cho từng chức năng đã hoàn thành

---

### Milestone 1: Core Foundation & DB Schema (Phần A)

#### 1.1. Backend Skeleton & Docker Setup (`backend/`)
- Tạo dự án Spring Boot 3.x (Java 21) với Maven/Gradle.
- Cấu hình Dependencies: `web`, `data-jpa`, `validation`, `flyway`, `mssql-jdbc`, `actuator`, `testcontainers`.
- Cấu hình `docker-compose.yml` cho SQL Server 2022 (`mcr.microsoft.com/mssql/server:2022-latest`) và Redis 7.
- Thiết lập Global Exception Handler (`@ControllerAdvice`) chuẩn hóa định dạng JSON lỗi.
- **Tài liệu sinh ra:** `docs/A1_backend_skeleton_and_infra.md` (kèm `curl /actuator/health`).

#### 1.2. Database Schema Design & Flyway Migrations
- Tạo `V1__init_schema.sql` trên SQL Server:
  - `location`, `location_alias`
  - `transport_operator`, `route`
  - `trip`, `data_source`, `external_trip`, `trip_price_history`
  - `pickup_point`, `seat`, `seat_hold`
  - `booking`, `booking_seat`, `payment`
- Đánh index tối ưu (`IX_trip_route_departure`, `IX_seat_trip_status`, `IX_seat_hold_expires`).
- Seed dữ liệu địa điểm mẫu (`V2__seed_locations.sql`) & nhà xe mẫu (`V3__seed_mock_sources.sql`).
- JPA Entities & Repository Integration Tests với SQL Server Testcontainer.
- **Tài liệu sinh ra:** `docs/A2_db_schema_and_migrations.md`.

---

### Milestone 2: Data Ingestion & Crawl Pipeline (Phần B)

#### 2.1. Mock Providers & Data Fetching (`crawldata/` & `backend/`)
- Xây dựng 2-3 Mock Providers (hoặc script cào dữ liệu từ public sources/JSON APIs) với format khác nhau (Provider A dùng `from`/`to`, Provider B dùng `origin`/`destination`).
- Định nghĩa interface `DataSource` & triển khai HttpClient / Jsoup ingest data.
- **Tài liệu sinh ra:** `docs/B1_data_sources_ingestion.md` (kèm `curl` trigger manual crawl).

#### 2.2. Normalization, Deduplication & Scheduler
- `TripNormalizer`: Chuẩn hóa địa điểm (Location Alias lookup/fuzzy match), timezone, mệnh giá tiền, enum loại xe (`SLEEPER`, `SEATER`, `LIMOUSINE`).
- Deduplication:
  - Hard dedup via `(source_id, source_trip_id)` unique constraint.
  - Soft dedup via canonical trip key (merge/duplicate resolution khi cùng operator, route, departure_time ±5 mins).
- Periodic Ingestion Scheduler với Spring `@Scheduled` & async fault tolerance per-source.
- Data Freshness (`FRESH`, `STALE`, `OUTDATED`) & Price History logger.
- **Tài liệu sinh ra:** `docs/B2_normalization_and_dedup.md` (kèm `curl` kiểm tra price history & freshness).

---

### Milestone 3: Search Engine, Ranking & Redis Caching (Phần C)

#### 3.1. Unified Search API & Filter
- Endpoint `GET /api/trips/search` với các tham số dynamic (Spring Data JPA Specification / QueryDSL).
- Hỗ trợ pagination, filter (khoảng giờ, khoảng giá, nhà xe, loại xe), sort (giá, giờ đi, thời gian di chuyển).
- Tích hợp Haversine Distance calculation dựa trên vị trí người dùng & điểm đón `pickup_point`.
- **Tài liệu sinh ra:** `docs/C1_search_api_and_filters.md` (kèm `curl` đầy đủ tham số query).

#### 3.2. Compare & Smart Ranking Engine
- Weighted Scoring Algorithm tính `recommendationScore` dựa trên: Giá tiền (35%), Giờ đi phù hợp (25%), Khoảng cách điểm đón (25%), Rating nhà xe (15%).
- **Tài liệu sinh ra:** `docs/C2_smart_ranking_and_compare.md`.

#### 3.3. Redis Caching Layer
- Cache kết quả tìm kiếm tĩnh theo cặp `(origin, destination, date)` với TTL ngắn (3-5 phút).
- Cache danh sách Locations/Operators với TTL dài.
- Cấu hình Cache Invalidation tự động khi Ingestion Pipeline cập nhật chuyến xe mới.
- **Tài liệu sinh ra:** `docs/C3_redis_caching_strategy.md`.

---

### Milestone 4: Seat Selection, Seat Hold & Concurrency Control (Phần D)

#### 4.1. Real-time Seat Map & Optimistic/Pessimistic Locking
- Endpoint `GET /api/trips/{tripId}/seats` lấy sơ đồ ghế & trạng thái (`AVAILABLE`, `HELD`, `BOOKED`).
- Endpoint `POST /api/seats/hold`: Giữ ghế trong 5 phút.
- Xử lý Race Condition khi nhiều user bấm giữ ghế cùng lúc:
  - `@Version` Optimistic Locking trên entity `Seat`.
  - Transaction Retry Mechanism / Pessimistic Locking (`SELECT FOR UPDATE`) khi đăng ký nhiều ghế cùng lúc.
  - Test Concurrency với ExecutorService / JMeter / k6.
- **Tài liệu sinh ra:** `docs/D1_seat_hold_concurrency.md` (kèm `curl` hold ghế và kịch bản test trùng ghế).

#### 4.2. Seat Hold Auto-release & Booking Flow
- Scheduled job quét `seat_hold` quá thời gian 5 phút và chuyển trạng thái về `AVAILABLE`.
- Endpoint `POST /api/bookings`: Tạo đơn đặt vé atomic từ danh sách ghế đang `HELD`.
- **Tài liệu sinh ra:** `docs/D2_booking_creation_and_auto_release.md` (kèm `curl` tạo đơn vé & hủy giữ ghế).

---

### Milestone 5: Payment Sandbox & Notification (Phần E)

#### 5.1. Payment Sandbox & Idempotent Webhook
- Integration với VNPay / MoMo / Stripe Test Sandbox.
- Webhook Handler đảm bảo Idempotency (dùng `idempotency_key` và unique constraint trong DB `payment`).
- Chuyển đổi trạng thái Booking (`PENDING` -> `PAID` / `CANCELLED`).
- **Tài liệu sinh ra:** `docs/E1_payment_sandbox_webhook.md` (kèm `curl` mock webhook callback).

#### 5.2. Email Notification Service
- Gửi mail vé xe điện tử (HTML Template) sau khi thanh toán thành công qua Spring Mail / Mailtrap sandbox.
- **Tài liệu sinh ra:** `docs/E2_notification_service.md`.

---

### Milestone 6: Frontend Development (Phần F)

#### 6.1. Single Page Application Setup (`frontend/`)
- Khởi tạo React + Vite + TS + TailwindCSS + TanStack Query + Zustand.
- Cấu trúc thư mục UI gọn gàng theo feature module.

#### 6.2. UI Pages Implementation
1. **Search & Filter Page:** Form tìm kiếm chuyến xe, autocomplete địa điểm, bộ lọc nhiều tiêu chí.
2. **Trip Comparison & Results:** Card hiển thị thông tin chuyến, badge `Recommended`, điểm đón gần nhất, chỉ số dữ liệu tươi `freshnessStatus`.
3. **Interactive Seat Map:** Sơ đồ chọn ghế trực quan (grid), đếm ngược TTL 5 phút khi ghế chuyển trạng thái `HELD`.
4. **Checkout & Payment Sandbox:** Điền thông tin hành khách & giả lập thanh toán.
5. **Booking Confirmation:** Xem mã vé & chi tiết lịch trình.
- **Tài liệu sinh ra:** `docs/F1_frontend_ui_guide.md`.

---

### Milestone 7: AI Travel Assistant (Phần H - Dynamic Tool Calling)

#### 7.1. Natural Language Search & Tool Calling (Spring AI)
- Endpoint `POST /api/assistant/chat`.
- Tích hợp Spring AI với 3 Tools chính: `TripSearchTool`, `BookingStatusTool`, `SeatHoldStatusTool`.
- LLM xử lý ngôn ngữ tự nhiên -> trích xuất tham số -> gọi Spring Boot Services thực (không truy vấn trực tiếp DB hay tự bịa chuyến xe).
- **Tài liệu sinh ra:** `docs/H1_ai_travel_assistant.md` (kèm `curl` câu hỏi mẫu).

---

### Milestone 8: DevOps, CI/CD, Observability & Load Testing (Phần G)

#### 8.1. Dockerization & CI/CD
- Multi-stage Dockerfile cho Backend & Nginx Dockerfile cho Frontend.
- GitHub Actions CI (`.github/workflows/ci.yml`) tự động build, test & kiểm tra code quality.

#### 8.2. Load Testing & README Documentation
- Viết k6 load test script giả lập 1,000 lượt tìm kiếm & 100 lượt tranh chấp giữ ghế cùng lúc.
- Tổng hợp tài liệu `README.md` chính của Repository kèm Architecture Diagram & Bảng phân tích Trade-offs.
- **Tài liệu sinh ra:** `docs/G1_load_test_and_deployment.md`.

---

## Verification Plan

### Automated Tests
- Unit Tests: Normalization, Deduplication logic, Smart Ranking scoring, Price History logic.
- Integration Tests: Testcontainers SQL Server & Redis cho Concurrent Seat Hold (`SeatConcurrencyTest`), Booking State Machine, Payment Webhook Idempotency.
- Command chạy test:
  ```bash
  cd backend && ./mvnw test
  ```

### Manual Verification & Documentation Audit
- Sau mỗi Milestone/Chức năng, kiểm tra tính đầy đủ của file tài liệu trong thư mục `docs/`.
- Thực thi trực tiếp các câu lệnh `curl` có trong file `.md` trên Terminal để xác nhận API hoạt động đúng như tài liệu mô tả.
