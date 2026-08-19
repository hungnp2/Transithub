package com.transithub.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "DTO Kết quả Tìm kiếm Chuyến xe Đã Phân Trang & Xếp Hạng")
public record SearchTripResponseDto(
        @Schema(description = "Tổng số chuyến xe thỏa mãn điều kiện", example = "45")
        long totalElements,

        @Schema(description = "Tổng số trang", example = "3")
        int totalPages,

        @Schema(description = "Trang hiện tại", example = "0")
        int currentPage,

        @Schema(description = "Kích thước trang", example = "20")
        int pageSize,

        @Schema(description = "Thông tin Nơi đi đã chuẩn hóa", example = "TP. Hồ Chí Minh (SGN)")
        String originLocationInfo,

        @Schema(description = "Thông tin Nơi đến đã chuẩn hóa", example = "Đà Lạt (DLT)")
        String destinationLocationInfo,

        @Schema(description = "Danh sách các chuyến xe thỏa mãn")
        List<SearchTripItemResponseDto> content
) {}
