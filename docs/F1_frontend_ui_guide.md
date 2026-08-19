# F1 Frontend UI Guide

## Mô tả chức năng & kiến trúc

Frontend đầu tiên của TransitHub được dựng trong `frontend/` bằng React + Vite + TypeScript, TailwindCSS, TanStack Query và Zustand. Giao diện tập trung vào luồng người dùng chính sau milestone ingestion:

- Tìm tuyến xe theo điểm đi, điểm đến, ngày đi và số ghế.
- Lọc kết quả theo nhà xe, dòng xe và mức giá tối đa.
- So sánh chuyến xe theo giá, thời gian, điểm đón, rating và trạng thái dữ liệu.
- Xem seat map nháp với trạng thái ghế `available`, `selected`, `held`, `booked`.
- Xem panel checkout sandbox để chuẩn bị cho milestone booking/payment.
- Tab demo `So sánh & xếp hạng`, `Vé của tôi`, `Trợ lý AI` để thể hiện các milestone tiếp theo trong cùng ngôn ngữ giao diện.
- Mock booking flow: chọn chuyến, chọn loại vé, seat map bên phải đổi theo mockdata, chọn ghế và mở popup thanh toán sandbox.
- Kết quả tìm kiếm có phân trang client-side, mặc định 8 chuyến/trang để danh sách không kéo dài quá màn hình.

Khi backend chưa chạy hoặc API chưa trả dữ liệu, app tự dùng dữ liệu mẫu cục bộ trong `src/data/fallback.ts` để UI vẫn hiển thị được.

## Ngôn ngữ thiết kế

Giao diện bám mẫu `transithub_design.html` do user cung cấp:

- Header tối, tab điều hướng dạng mono number.
- Hero tuyến xe với card giờ đi/giờ đến.
- Search panel nền giấy, pill filters và dải giá theo ngày.
- Ticket result card có đường xé, badge `Fresh`, `Recommended`, tiện ích chuyến và trust strip.
- Sidebar seat map sticky, receipt checkout, boarding pass và AI chat panel.

## API / Endpoint

Frontend hiện gọi các endpoint backend đã có:

| Method | Endpoint | Mục đích |
| --- | --- | --- |
| `GET` | `/api/v1/locations` | Lấy danh sách địa điểm cho form tìm kiếm |
| `GET` | `/api/v1/operators` | Lấy danh sách nhà xe cho bộ lọc |
| `GET` | `/api/v1/trips` | Lấy danh sách chuyến xe canonical |

Biến môi trường tùy chọn:

```bash
VITE_API_BASE_URL=http://localhost:8080
```

Khi chạy Vite local, `/api` được proxy về `http://localhost:8080` trong `vite.config.ts`.

## Curl kiểm thử API

```bash
curl -s http://localhost:8080/api/v1/locations
curl -s http://localhost:8080/api/v1/operators
curl -s http://localhost:8080/api/v1/trips
```

## Chạy frontend

```bash
cd frontend
npm install
npm run dev
```

Mở `http://localhost:5173`.

## Kiểm thử & maintenance

```bash
cd frontend
npm run build
```

Ghi chú:

- Client-side filtering đang bám dữ liệu từ `GET /api/v1/trips` vì Search API milestone C chưa có.
- Seat map và checkout hiện là UI preview, chưa gọi API giữ ghế/thanh toán.
- Loại vé, trạng thái ghế và popup thanh toán đang dùng mockdata FE trong `src/data/ticketTypes.ts`.
- Khi backend bổ sung `/api/v1/trips/search`, `/api/v1/trips/{id}/seats`, `/api/v1/seats/hold`, nên chuyển logic lọc/seat state sang API thật.
