# Milestone A1: Backend Skeleton, Infra & Database Core Documentation

## 1. Overview & Architecture

Hạ tầng nền tảng cho dự án **TransitHub** bao gồm:
- **Backend Service:** Java 21 + Spring Boot 3.2.3 (Modular Monolith)
- **Database Engine:** MySQL 8.0 (Containerized via Docker / Local instance)
- **Database Migration:** Flyway 9.x với MySQL dialect
- **Caching & Distributed Locks:** Redis 7 (`redis:7-alpine`)
- **Documentation & Observability:** Springdoc OpenAPI / Swagger UI & Spring Boot Actuator

---

## 2. Infrastructure Setup (Docker Compose)

File cấu hình Docker Compose được lưu tại: [`docker-compose.yml`](file:///Users/mac/2026/Dự%20án/docker-compose.yml)

### Services & Ports Matrix:

| Service Name | Image | Host Port | Container Port | Health Check |
|---|---|---|---|---|
| `mysql` | `mysql:8.0` | `3307` (Docker) / `3306` (Local) | `3306` | `mysqladmin ping` |
| `redis` | `redis:7-alpine` | `6379` | `6379` | `redis-cli ping` |

---

## 3. Database Migration Schemas (Flyway)

Toàn bộ migration được tự động thực thi bởi Flyway khi ứng dụng khởi động.

1. [`V1__init_schema.sql`](file:///Users/mac/2026/Dự%20án/backend/src/main/resources/db/migration/V1__init_schema.sql): Tạo cấu trúc bảng MySQL (`location` có mã `code` duy nhất, `location_alias` nối bằng `location_code`, `transport_operator`, `route`, `trip`, `data_source`, `external_trip`, `trip_price_history`, `pickup_point`, `seat`, `seat_hold`, `booking`, `booking_seat`, `payment`) và các Index hiệu năng cao.
2. [`V2__seed_locations.sql`](file:///Users/mac/2026/Dự%20án/backend/src/main/resources/db/migration/V2__seed_locations.sql): Nạp đầy đủ 63 tỉnh/thành phố Việt Nam & các bến xe du lịch trọng điểm (Sapa, Hội An, Phú Quốc, Nha Trang, Đà Lạt...) cùng bộ từ khóa Alias tìm kiếm cực thông minh (Sài Gòn, TPHCM, Đất Cảng, Đảo Ngọc...).
3. [`V3__seed_mock_sources.sql`](file:///Users/mac/2026/Dự%20án/backend/src/main/resources/db/migration/V3__seed_mock_sources.sql): Nạp danh sách nhà xe mẫu (Phương Trang, Thành Bưởi...) & các Data Source (Mock Provider A, Mock Provider B, GTFS Feed).

---

## 4. API Verification & Executable `curl` Commands

### 4.1. Health Check (Spring Actuator)

Kiểm tra trạng thái kết nối tới MySQL & Redis:

```bash
curl -X GET "http://localhost:8080/actuator/health" \
     -H "Accept: application/json"
```

**Expected Response:**
```json
{
   "status" : "UP",
   "components" : {
      "db" : {
         "status" : "UP",
         "details" : {
            "database" : "MySQL",
            "validationQuery" : "isValid()"
         }
      },
      "redis" : {
         "status" : "UP",
         "details" : {
            "version" : "7.4.10"
         }
      },
      "ping" : {
         "status" : "UP"
      }
   }
}
```

### 4.2. API Documentation (OpenAPI / Swagger)

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON Spec:
```bash
curl -X GET "http://localhost:8080/v3/api-docs" \
     -H "Accept: application/json"
```

---

## 5. Maintenance & Operational Commands

### Khởi động Hạ tầng Docker:
```bash
docker compose up -d
```

### Kiểm tra Logs MySQL & Redis:
```bash
docker compose logs -f mysql
docker compose logs -f redis
```

### Chạy Backend & Build:
```bash
cd backend
./mvnw clean compile
./mvnw test
./mvnw spring-boot:run
```
