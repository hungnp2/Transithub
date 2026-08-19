package com.transithub.search.dto;

import com.transithub.trip.dto.TripResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "DTO Kết quả Chuyến xe Chuẩn sau khi Gom & Chấm điểm Smart Ranking")
public record SearchTripItemResponseDto(
        @Schema(description = "Mã định danh chuyến xe duy nhất", example = "TRIP-202608200800")
        String tripId,

        @Schema(description = "Mã Nhà Xe", example = "FUTA")
        String operatorCode,

        @Schema(description = "Tên Nhà Xe", example = "Phương Trang (FUTA Bus Lines)")
        String operatorName,

        @Schema(description = "Đánh giá chất lượng Nhà Xe (thang điểm 5.0)", example = "4.70")
        BigDecimal operatorRating,

        @Schema(description = "Mã Nơi Đi", example = "SGN")
        String originLocationCode,

        @Schema(description = "Tên Nơi Đi", example = "TP. Hồ Chí Minh")
        String originLocationName,

        @Schema(description = "Mã Nơi Đến", example = "DLT")
        String destinationLocationCode,

        @Schema(description = "Tên Nơi Đến", example = "Đà Lạt")
        String destinationLocationName,

        @Schema(description = "Thời gian Khởi hành", example = "2026-08-20T08:00:00+07:00")
        OffsetDateTime departureTime,

        @Schema(description = "Thời gian Đến nơi dự kiến", example = "2026-08-20T14:00:00+07:00")
        OffsetDateTime arrivalTime,

        @Schema(description = "Giá gốc chuẩn từ nhà xe (VNĐ)", example = "300000")
        BigDecimal basePrice,

        @Schema(description = "Giá tốt nhất hiện có trên các sàn (VNĐ)", example = "290000")
        BigDecimal minOfferPrice,

        @Schema(description = "Mã Loại xe", example = "LIMOUSINE")
        String vehicleTypeCode,

        @Schema(description = "Tên Loại xe", example = "Xe Limousine VIP")
        String vehicleTypeName,

        @Schema(description = "Tổng số ghế trên xe", example = "34")
        Integer totalSeats,

        @Schema(description = "Số ghế còn trống", example = "18")
        Integer availableSeats,

        @Schema(description = "Điểm Smart Ranking giới thiệu (Thang điểm 0.0 - 100.0)", example = "92.5")
        Double recommendationScore,

        @Schema(description = "Danh sách giá vé từ các sàn đối tác (VeXeRe, RedBus, FUTA...)")
        List<TripOfferDto> offers,

        @Schema(description = "Danh sách Điểm Đón & Điểm Trả")
        List<TripResponse.StopPointResponse> stopPoints
) {}
