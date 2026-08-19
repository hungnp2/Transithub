package com.transithub.seat.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO Thông tin Ghế ngồi trên xe")
public record SeatResponseDto(
        @Schema(description = "ID Ghế", example = "101")
        Long id,

        @Schema(description = "Mã Ghế (VD: A1, A2, B5)", example = "A1")
        String seatCode,

        @Schema(description = "Trạng thái ghế (AVAILABLE, HELD, BOOKED)", example = "AVAILABLE")
        String status,

        @Schema(description = "Phiên bản Optimistic Lock", example = "0")
        Long version
) {}
