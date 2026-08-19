package com.transithub.seat.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "DTO Kết quả Giữ ghế thời gian thực thành công")
public record SeatHoldResponseDto(
        @Schema(description = "Mã token giữ ghế duy nhất", example = "HOLD-SESSION-987654-202608191400")
        String holdToken,

        @Schema(description = "Mã chuyến xe", example = "TRIP-202608200800")
        String tripId,

        @Schema(description = "Danh sách mã ghế đã giữ", example = "[\"A1\", \"A2\"]")
        List<String> heldSeatCodes,

        @Schema(description = "Thời gian hết hạn giữ chỗ (10 phút kể từ khi giữ)", example = "2026-08-19T14:10:00+07:00")
        OffsetDateTime expiresAt,

        @Schema(description = "Tạm tính tổng tiền vé (VNĐ)", example = "600000")
        BigDecimal totalAmount
) {}
