# F1 Frontend UI Guide - Tích Hợp Toàn Diện API Backend

## 1. Mô tả chức năng & kiến trúc

Frontend của TransitHub được xây dựng trong `frontend/` bằng **React 18 + Vite + TypeScript**, **TailwindCSS**, **TanStack Query** và **Zustand**. 

Toàn bộ luồng người dùng đã được kết nối trực tiếp với hệ thống Backend APIs:
1. **Tìm kiếm & Bộ lọc Chuyến xe:** Tự động nạp dữ liệu địa điểm (`/api/v1/locations`), nhà xe (`/api/v1/operators`) và danh sách chuyến (`/api/v1/trips`).
2. **Sơ đồ Ghế Thời Gian Thực (`Real-time Seat Map`):** Gọi `GET /api/v1/seats/map/{tripId}` tự động đồng bộ theo chu kỳ 10s, hiển thị sơ đồ 2 tầng hoặc 1 sàn phù hợp với loại xe (Limousine/Giường nằm/Ghế ngồi).
3. **Giữ chỗ & Đặt vé (`Seat Hold & Booking Core`):**
   - Bấm giữ ghế gọi `POST /api/v1/seats/hold` (Optimistic Locking `@Version`).
   - Tạo đơn đặt vé chính thức `POST /api/v1/bookings` nhận `bookingCode`.
4. **Cổng thanh toán Sandbox Đa kênh (`Payment Sandbox & Webhook`):**
   - Hỗ trợ chọn kênh **VNPay**, **MoMo**, **Stripe**.
   - Khởi tạo giao dịch qua `POST /api/v1/payments/initiate`.
   - Giả lập Webhook/IPN tức thì qua `POST /api/v1/payments/webhook` với cơ chế **Idempotency**.
5. **Tra cứu Vé & Xem Vé Điện Tử HTML (`E-Ticket & Notifications`):**
   - Tab "Vé của tôi" cho phép tra cứu mã vé qua `GET /api/v1/bookings/{bookingCode}`.
   - Nút **"Xem Vé Điện Tử HTML"** mở giao diện vé HTML responsive trực tiếp từ endpoint `GET /api/v1/notifications/email/preview/{bookingCode}`.
   - Nút **"Gửi lại vé qua Email"** gọi `POST /api/v1/notifications/email/resend/{bookingCode}`.

---

## 2. Danh Sách Endpoint Đã Được Kết Nối

| Method | Endpoint | Mục đích trên Frontend |
| :--- | :--- | :--- |
| `GET` | `/api/v1/locations` | Nạp danh sách điểm đi / điểm đến |
| `GET` | `/api/v1/operators` | Nạp danh sách nhà xe đối tác |
| `GET` | `/api/v1/trips` | Lấy danh sách chuyến xe canonical |
| `GET` | `/api/v1/search/trips` | Tìm kiếm & lọc đa tiêu chí |
| `GET` | `/api/v1/seats/map/{tripId}` | Sơ đồ ghế thời gian thực |
| `POST` | `/api/v1/seats/hold` | Giữ ghế trong 10 phút |
| `POST` | `/api/v1/bookings` | Tạo đơn đặt vé |
| `GET` | `/api/v1/bookings/{bookingCode}` | Tra cứu chi tiết vé theo mã |
| `POST` | `/api/v1/payments/initiate` | Khởi tạo thanh toán Sandbox |
| `POST` | `/api/v1/payments/webhook` | Giả lập Webhook callback |
| `GET` | `/api/v1/notifications/email/preview/{bookingCode}` | Mở vé điện tử HTML E-Ticket |
| `POST` | `/api/v1/notifications/email/resend/{bookingCode}` | Gửi lại email xác nhận vé |

---

## 3. Khởi Chạy & Kiểm Thử Frontend

```bash
cd frontend
npm install
npm run dev
```

Truy cập: `http://localhost:5173`.
Toàn bộ request `/api` tự động được proxy sang `http://localhost:8080` (Backend Spring Boot).
