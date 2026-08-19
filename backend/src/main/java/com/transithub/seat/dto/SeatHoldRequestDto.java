package com.transithub.seat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(description = "DTO Yêu cầu Giữ ghế thời gian thực (10 phút)")
public record SeatHoldRequestDto(
        @Schema(description = "Mã chuyến xe", example = "TRIP-202608200800", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "tripId không được để trống")
        String tripId,

        @Schema(description = "Danh sách mã ghế muốn giữ", example = "[\"A1\", \"A2\"]", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "Danh sách ghế giữ không được để trống")
        List<String> seatCodes,

        @Schema(description = "Mã phiên làm việc / ID thiết bị khách hàng", example = "SESSION-987654")
        String sessionId
) {}
