package com.transithub.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "DTO Yêu cầu Tìm kiếm Chuyến xe Đa Tiêu Chí")
public record SearchTripRequestDto(
        @Schema(description = "Mã/Tên/Viết tắt Nơi đi (VD: SGN, Sài Gòn, TP.HCM, HAN, Hà Nội)", example = "SGN")
        String origin,

        @Schema(description = "Mã/Tên/Viết tắt Nơi đến (VD: DLT, Đà Lạt, HPG, Hải Phòng)", example = "DLT")
        String destination,

        @Schema(description = "Ngày khởi hành (Định dạng YYYY-MM-DD)", example = "2026-08-20")
        LocalDate departureDate,

        @Schema(description = "Giá vé nhỏ nhất (VNĐ)", example = "100000")
        BigDecimal minPrice,

        @Schema(description = "Giá vé lớn nhất (VNĐ)", example = "500000")
        BigDecimal maxPrice,

        @Schema(description = "Lọc theo Mã nhà xe (VD: FUTA, HOA_MAI, THANH_BUOI)", example = "FUTA")
        String operatorCode,

        @Schema(description = "Lọc theo Loại xe (VD: SLEEPER, LIMOUSINE, SEATER, CABIN)", example = "LIMOUSINE")
        String vehicleTypeCode,

        @Schema(description = "Lọc theo Khung giờ khởi hành (MORNING: 0h-12h, AFTERNOON: 12h-18h, EVENING: 18h-24h)", example = "MORNING")
        String timeRange,

        @Schema(description = "Tiêu chí Sắp xếp (RECOMMENDED, PRICE_ASC, PRICE_DESC, DEPARTURE_TIME_ASC)", example = "RECOMMENDED")
        String sortBy,

        @Schema(description = "Trang cần xem (mặc định: 0)", example = "0")
        Integer page,

        @Schema(description = "Số lượng bản ghi mỗi trang (mặc định: 20)", example = "20")
        Integer size
) {
    public int getValidPage() {
        return (page != null && page >= 0) ? page : 0;
    }

    public int getValidSize() {
        return (size != null && size > 0 && size <= 100) ? size : 20;
    }

    public String getValidSortBy() {
        return (sortBy != null && !sortBy.isBlank()) ? sortBy.toUpperCase() : "RECOMMENDED";
    }
}
