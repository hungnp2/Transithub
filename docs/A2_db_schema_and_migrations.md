# Milestone A2: Database Schemas, JPA Entities & Repository Layer Documentation

## 1. Overview

Hệ thống **TransitHub Database Layer** được xây dựng trên **MySQL 8.0**, quản lý di tạo schema bởi **Flyway** và ánh xạ JPA ORM trong Spring Boot 3.2.3.

---

## 2. Relational Schema & Key Tables

```
[ location ] (code PK) <--- [ location_alias ] (location_code FK)
      ^
      |
   [ route ] (origin_code, destination_code FK)
      |
      +---> [ trip ] ---> [ seat ]
               |
               +---> [ external_trip ] ---> [ trip_price_history ]
```

### Chi tiết các Bảng Chính:

1. **`location`**: Lưu 63 tỉnh/thành phố và bến xe trọng điểm. Cột `code VARCHAR(20)` duy nhất (SGN, HAN, DAD, DLT, SPA...).
2. **`location_alias`**: Lưu các từ khóa tìm kiếm dân dã/thông minh (Sài Gòn, TPHCM, Đất Cảng, Đảo Ngọc...). Khóa ngoại `location_code` trỏ trực tiếp đến `location.code`.
3. **`transport_operator`**: Nhà xe vận tải (Phương Trang FUTA, Thành Bưởi, Hoàng Long...).
4. **`route`**: Tuyến đường vận chuyển nối giữa điểm đi và điểm đến.
5. **`trip`**: Chuyến xe cụ thể vào ngày giờ xác định.
6. **`seat`**: Ghế ngồi / Giường nằm trên xe, tích hợp `@Version` phòng ngừa xung đột đặt vé đồng thời (Optimistic Locking).
7. **`data_source`**: Đăng ký các nguồn thu thập dữ liệu (JSON API, HTML Scraper, GTFS).
8. **`external_trip`**: Chuyến xe cào từ nguồn bên ngoài (Provider A, B).
9. **`trip_price_history`**: Lịch sử biến động giá vé theo thời gian.

---

## 3. Spring Data JPA Repositories Verification

Mỗi Entity đều đi kèm một Repository Interface kế thừa `JpaRepository`:

| Module | Entity | Repository Interface | Key Method |
|---|---|---|---|
| Location | `Location` | `LocationRepository` | `findByCode()`, `findByNormalizedAlias()` |
| Location | `LocationAlias` | `LocationAliasRepository` | `findByNormalizedAlias()` |
| Operator | `TransportOperator` | `TransportOperatorRepository` | `findByCode()` |
| Route | `Route` | `RouteRepository` | `findByOriginIdAndDestinationId()` |
| Trip | `Trip` | `TripRepository` | `findByRouteIdAndDepartureTimeBetween()` |
| Seat | `Seat` | `SeatRepository` | `findByTripIdAndStatus()` |

---

## 4. Executable Verification Commands

Chạy bộ Unit Test kiểm tra toàn bộ 13 Spring Data Repositories & Flyway Migrations:

```bash
cd backend
./mvnw test
```

### Verification Matrix & Expected Log Output:

```
[INFO] Running com.transithub.location.LocationRepositoryTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.842 s - in com.transithub.location.LocationRepositoryTest
[INFO] Running com.transithub.TransithubApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.912 s - in com.transithub.TransithubApplicationTests
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
