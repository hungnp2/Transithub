# Tài liệu Chức năng & API: Bộ Máy Tìm Kiếm Chuyến Xe & So Sánh Giá Đa Nguồn (Milestone 3)

## 1. Mô Tả Kiến Trúc & Tính Năng

Hệ thống Tìm Kiếm Chuyến Xe TransitHub (`Search Engine API`) tích hợp các cơ chế xử lý nâng cao:

1. **Nhận diện Nơi đi & Nơi đến Linh hoạt (Location Alias Matching):**
   * Cho phép người dùng nhập Mã địa danh (`SGN`), Tên đầy đủ (`TP. Hồ Chí Minh`), hoặc Tên viết tắt/biệt danh (`Sài Gòn`, `TPHCM`, `HCMC`).
   * Hệ thống tự động tra cứu bảng `LocationAlias` và `Location` để tìm đúng mã quy chuẩn (`SGN`).
2. **So Sánh Giá Đa Nguồn (`trip_offer`):**
   * Mỗi chuyến xe chuẩn (`trip`) hiển thị danh sách giá niêm yết từ các sàn đối tác (*VeXeRe, RedBus, FUTA Bus Lines*).
   * Tự động đánh dấu cờ `isBestPrice = true` cho sàn đối tác bán vé rẻ nhất và sinh đường dẫn đặt vé trực tiếp (`bookingUrl`).
3. **Thuật Toán Chấm Điểm Ưu Tiên (`SmartRankingEngine`):**
   * Tự động tính thang điểm `recommendationScore` (0.0 - 100.0) cho từng chuyến xe dựa trên 4 trọng số:
     - **Giá bán cạnh tranh (35%)**: So sánh với giá trung bình toàn tuyến.
     - **Đánh giá nhà xe (25%)**: Điểm rating của nhà xe (thang 5.0).
     - **Tỷ lệ ghế trống (20%)**: Ưu tiên chuyến còn nhiều ghế khả dụng.
     - **Độ tiện nghi (20%)**: Loại xe (*Cabin/Limousine VIP = 100đ, Giường nằm = 85đ, Ghế ngồi = 70đ*).

---

## 2. Danh Sách Endpoint API

### `GET /api/v1/search/trips`

#### **Query Parameters:**
| Parameter | Type | Required | Description | Example |
| :--- | :--- | :---: | :--- | :--- |
| `origin` | String | No | Mã/Tên/Viết tắt Nơi đi (Mặc định: `SGN`) | `Sài Gòn` |
| `destination` | String | No | Mã/Tên/Viết tắt Nơi đến (Mặc định: `DLT`) | `Đà Lạt` |
| `departureDate` | Date | No | Ngày đi (Định dạng `YYYY-MM-DD`) | `2026-08-20` |
| `minPrice` | Number | No | Giá bán nhỏ nhất (VNĐ) | `200000` |
| `maxPrice` | Number | No | Giá bán lớn nhất (VNĐ) | `450000` |
| `operatorCode` | String | No | Mã nhà xe | `FUTA` |
| `vehicleTypeCode` | String | No | Mã loại xe (`SLEEPER`, `LIMOUSINE`, `SEATER`, `CABIN`) | `LIMOUSINE` |
| `timeRange` | String | No | Khung giờ khởi hành (`MORNING`: 0h-12h, `AFTERNOON`: 12h-18h, `EVENING`: 18h-24h) | `MORNING` |
| `sortBy` | String | No | Tiêu chí sắp xếp (`RECOMMENDED`, `PRICE_ASC`, `PRICE_DESC`, `DEPARTURE_TIME_ASC`) | `RECOMMENDED` |
| `page` | Integer | No | Số trang (Mặc định `0`) | `0` |
| `size` | Integer | No | Số bản ghi/trang (Mặc định `20`) | `20` |

---

## 3. Mẫu Lệnh `curl` Kiểm Thử Trực Tiếp

### Lệnh 1: Tìm chuyến xe Sài Gòn -> Đà Lạt (Dùng Alias viết tắt `Sài Gòn`)
```bash
curl -X GET "http://localhost:8080/api/v1/search/trips?origin=S%C3%A0i%20G%C3%B2n&destination=%C4%90%C3%A0%20L%E1%BA%A1t&departureDate=2026-08-20&sortBy=RECOMMENDED" \
  -H "Accept: application/json"
```

### Lệnh 2: Tìm chuyến xe theo Mã vị trí `SGN` -> `DLT`, Lọc xe Limousine & Giá < 400.000 VNĐ
```bash
curl -X GET "http://localhost:8080/api/v1/search/trips?origin=SGN&destination=DLT&vehicleTypeCode=LIMOUSINE&maxPrice=400000&sortBy=PRICE_ASC" \
  -H "Accept: application/json"
```

---

## 4. Response JSON Mẫu

```json
{
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0,
  "pageSize": 20,
  "originLocationInfo": "TP. Hồ Chí Minh (SGN)",
  "destinationLocationInfo": "Đà Lạt (DLT)",
  "content": [
    {
      "tripId": "TRIP-202608200800",
      "operatorCode": "FUTA",
      "operatorName": "Phương Trang (FUTA Bus Lines)",
      "operatorRating": 4.70,
      "originLocationCode": "SGN",
      "originLocationName": "TP. Hồ Chí Minh",
      "destinationLocationCode": "DLT",
      "destinationLocationName": "Đà Lạt",
      "departureTime": "2026-08-20T08:00:00+07:00",
      "arrivalTime": "2026-08-20T14:00:00+07:00",
      "basePrice": 300000,
      "minOfferPrice": 290000,
      "vehicleTypeCode": "LIMOUSINE",
      "vehicleTypeName": "Xe Limousine VIP",
      "totalSeats": 34,
      "availableSeats": 18,
      "recommendationScore": 92.5,
      "offers": [
        {
          "sourceCode": "REDBUS",
          "sourceName": "RedBus.vn Official Web Scraper",
          "sourceTripId": "REDBUS-SGN-DLT-1",
          "price": 290000,
          "bookingUrl": "https://www.redbus.vn/ve-xe-khach/tuyen-duong/tp-ho-chi-minh-di-da-lat",
          "isBestPrice": true
        },
        {
          "sourceCode": "VEXERE",
          "sourceName": "VeXeRe.com Official Web Scraper",
          "sourceTripId": "VEXERE-SGN-DLT-1",
          "price": 300000,
          "bookingUrl": "https://vexere.com/vi-VN/ve-xe-khach-tu-tp-ho-chi-minh-di-da-lat.html",
          "isBestPrice": false
        }
      ]
    }
  ]
}
```
