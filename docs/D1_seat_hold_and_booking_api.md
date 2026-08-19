# Tài liệu Chức năng & API: Sơ Đồ Ghế, Giữ Chỗ Thời Gian Thực & Đặt Vé Chính Thức (Milestone 4)

## 1. Mô Tả Kiến Trúc & Tính Năng

Hệ thống Quản lý Sơ đồ Ghế & Đặt vé (`Seat Selection & Booking Core`) triển khai các cơ chế kiểm soát đồng thời & đặt chỗ nâng cao:

1. **Sơ Đồ Ghế Thời Gian Thực (`Real-time Seat Map`):**
   * Endpoint `GET /api/v1/seats/map/{tripId}` trả về trạng thái chi tiết của từng ghế trên xe (`AVAILABLE`, `HELD`, `BOOKED`).
   * Tự động giải phóng các ghế giữ quá hạn 10 phút.
2. **Giữ Chỗ Thời Gian Thực 10 Phút (`Real-time Seat Hold`):**
   * Endpoint `POST /api/v1/seats/hold` khóa tạm thời các ghế được chọn trong vòng 10 phút để người dùng nhập thông tin đặt vé.
   * Áp dụng **Optimistic Locking trên trường `@Version` của Entity `Seat`** để chặn triệt để tình trạng 2 khách cùng bấm giữ 1 ghế tại cùng một thời điểm.
   * Sinh mã `holdToken` duy nhất để truyền sang bước Đặt vé chính thức.
3. **Tạo Đơn Đặt Vé Chính Thức (`Core Booking Creation`):**
   * Endpoint `POST /api/v1/bookings` kiểm tra tính hợp lệ của `holdToken`, sinh mã Đơn hàng duy nhất `bookingCode` (VD: `THB-20260819-9812`), đổi trạng thái ghế sang `BOOKED` và lưu vết đơn hàng.

---

## 2. Danh Sách Endpoint API

### 2.1. `GET /api/v1/seats/map/{tripId}`
Lấy sơ đồ ghế và trạng thái khả dụng của chuyến xe.

### 2.2. `POST /api/v1/seats/hold`
Giữ ghế tạm thời trong 10 phút.

#### **Request Body Mẫu:**
```json
{
  "tripId": "TRIP-202608200800",
  "seatCodes": ["A1", "A2"],
  "sessionId": "SESSION-CUSTOMER-987"
}
```

#### **Response Body Mẫu:**
```json
{
  "holdToken": "HOLD-SESSION-CUSTOMER-987-1787148600000",
  "tripId": "TRIP-202608200800",
  "heldSeatCodes": ["A1", "A2"],
  "expiresAt": "2026-08-19T14:20:00+07:00",
  "totalAmount": 600000.00
}
```

---

### 2.3. `POST /api/v1/bookings`
Xác nhận tạo đơn đặt vé chính thức.

#### **Request Body Mẫu:**
```json
{
  "tripId": "TRIP-202608200800",
  "holdToken": "HOLD-SESSION-CUSTOMER-987-1787148600000",
  "passengerName": "Nguyễn Văn B",
  "passengerPhone": "0909999888",
  "passengerEmail": "nguyenvanb@gmail.com"
}
```

#### **Response Body Mẫu:**
```json
{
  "id": 1001,
  "bookingCode": "THB-20260819-9821",
  "tripId": "TRIP-202608200800",
  "operatorName": "Phương Trang (FUTA Bus Lines)",
  "customerName": "Nguyễn Văn B",
  "customerPhone": "0909999888",
  "customerEmail": "nguyenvanb@gmail.com",
  "bookedSeats": ["A1", "A2"],
  "totalAmount": 600000.00,
  "status": "CONFIRMED",
  "createdAt": "2026-08-19T14:10:00+07:00"
}
```

---

## 3. Mẫu Lệnh `curl` Kiểm Thử Trực Tiếp

### Lệnh 1: Lấy sơ đồ ghế chuyến xe `TRIP-202608200800`
```bash
curl -X GET "http://localhost:8080/api/v1/seats/map/TRIP-202608200800" \
  -H "Accept: application/json"
```

### Lệnh 2: Giữ 2 ghế `A1`, `A2` trong 10 phút
```bash
curl -X POST "http://localhost:8080/api/v1/seats/hold" \
  -H "Content-Type: application/json" \
  -d '{
    "tripId": "TRIP-202608200800",
    "seatCodes": ["A1", "A2"],
    "sessionId": "SESSION-CUST-101"
  }'
```

### Lệnh 3: Tạo Đơn Đặt Vé Chính Thức
```bash
curl -X POST "http://localhost:8080/api/v1/bookings" \
  -H "Content-Type: application/json" \
  -d '{
    "tripId": "TRIP-202608200800",
    "holdToken": "<DÁN_HOLD_TOKEN_TỪ_BƯỚC_2_VÀO_ĐÂY>",
    "passengerName": "Nguyễn Văn B",
    "passengerPhone": "0909999888",
    "passengerEmail": "nguyenvanb@gmail.com"
  }'
```
