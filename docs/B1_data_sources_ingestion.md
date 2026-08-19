# Milestone B1: Data Ingestion & Crawl Pipeline Documentation

## 1. Overview & Architecture

Hệ thống **TransitHub Data Ingestion Pipeline** thu thập dữ liệu chuyến xe từ nhiều đối tác và nguồn cào đa dạng:
- **Provider A (JSON REST API):** Trả về mảng JSON chứa các chuyến xe của nhà xe FUTA, Thành Bưởi...
- **Provider B (HTML Web Scraper):** Trả về trang Web HTML chứa bảng lịch trình xe khách (sử dụng Jsoup để bóc tách DOM).
- **Normalizer Engine (`TripNormalizer`):** Chuẩn hóa tên địa điểm thô (*"Sài Gòn"*, *"HCMC"*, *"Mũi Né"*, *"Phong Nha"*) thành mã chuẩn ISO (`SGN`, `PTH`, `QBH`), chuẩn hóa loại xe (*Giường nằm, Limousine, Ghế ngồi*), múi giờ `Asia/Ho_Chi_Minh`.
- **Deduplication Engine (`DedupService`):**
  - **Hard Dedup:** Kiểm tra khóa duy nhất `(source_id, source_trip_id)` trong bảng `external_trip`.
  - **Soft Dedup & Merging:** Nhóm các chuyến xe từ nhiều nguồn cào vào cùng một chuyến xe chuẩn `Trip` theo `(route_id, operator_id, departure_time, vehicle_type)`.
  - **Price History Tracking:** Ghi nhật ký biến động giá vé vào bảng `trip_price_history`.
- **Ingestion Scheduler (`IngestionScheduler`):** Tự động quét và thu thập dữ liệu định kỳ mỗi 30 phút.

---

## 2. Mock Data Source Endpoints

Dự án cung cấp 2 Mock Controller giả lập các nguồn cào bên ngoài:

1. **Provider A (JSON API):** `GET /api/v1/mock/provider-a/trips`
2. **Provider B (HTML Scraper Target):** `GET /api/v1/mock/provider-b/trips-page`

---

## 3. Ingestion Pipeline Verification & Executable `curl` Commands

### 3.1. Kích hoạt cào dữ liệu toàn bộ Nguồn Nguồn cào (Trigger All Sources)

```bash
curl -X POST "http://localhost:8080/api/v1/ingestion/trigger" \
     -H "Accept: application/json"
```

### 3.2. Kích hoạt cào dữ liệu cho Nguồn chỉ định (Single Source ID)

```bash
# Provider A (ID = 1)
curl -X POST "http://localhost:8080/api/v1/ingestion/trigger/1" \
     -H "Accept: application/json"

# Provider B (ID = 2)
curl -X POST "http://localhost:8080/api/v1/ingestion/trigger/2" \
     -H "Accept: application/json"
```

### 3.3. Xem danh sách Chuyến xe Chuẩn đã gộp (Canonical Merged Trips)

```bash
curl -X GET "http://localhost:8080/api/v1/trips" \
     -H "Accept: application/json"
```

---

## 4. Operational & Test Verification

Chạy toàn bộ bộ test kiểm thử tự động của Ingestion Pipeline (Bao gồm Provider A, Provider B, Normalization và Merging):

```bash
cd backend
./mvnw test
```

### Expected Output:
```
[INFO] Running com.transithub.ingestion.IngestionPipelineTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.250 s - in com.transithub.ingestion.IngestionPipelineTest
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
