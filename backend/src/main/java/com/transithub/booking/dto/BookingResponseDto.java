package com.transithub.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "DTO Kết quả Đơn đặt vé xe thành công")
public record BookingResponseDto(
        @Schema(description = "ID Đơn đặt vé", example = "1001")
        Long id,

        @Schema(description = "Mã Đơn đặt vé duy nhất (Booking Code)", example = "THB-20260819-9812")
        String bookingCode,

        @Schema(description = "Mã chuyến xe", example = "TRIP-202608200800")
        String tripId,

        @Schema(description = "Tên Nhà Xe", example = "Phương Trang (FUTA Bus Lines)")
        String operatorName,

        @Schema(description = "Họ tên hành khách", example = "Nguyễn Văn A")
        String customerName,

        @Schema(description = "Số điện thoại hành khách", example = "0901234567")
        String customerPhone,

        @Schema(description = "Email hành khách", example = "nguyenvana@gmail.com")
        String customerEmail,

        @Schema(description = "Danh sách mã ghế đã đặt", example = "[\"A1\", \"A2\"]")
        List<String> bookedSeats,

        @Schema(description = "Tổng tiền thanh toán (VNĐ)", example = "600000")
        BigDecimal totalAmount,

        @Schema(description = "Trạng thái đơn hàng (CONFIRMED, PAID, CANCELLED)", example = "CONFIRMED")
        String status,

        @Schema(description = "Thời gian tạo đơn", example = "2026-08-19T14:10:00+07:00")
        OffsetDateTime createdAt
) {}
