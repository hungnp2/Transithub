package com.transithub.search.controller;

import com.transithub.search.dto.SearchTripRequestDto;
import com.transithub.search.dto.SearchTripResponseDto;
import com.transithub.search.service.SearchTripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/search")
@Tag(name = "4. API Bộ Máy Tìm Kiếm Vé Xe & So Sánh Giá", description = "API Tìm kiếm Chuyến xe Đa tiêu chí, Hỗ trợ Alias Địa danh, So sánh Giá đa nguồn (VeXeRe, RedBus, FUTA) và Xếp hạng Smart Ranking")
public class SearchController {

    private final SearchTripService searchTripService;

    public SearchController(SearchTripService searchTripService) {
        this.searchTripService = searchTripService;
    }

    @GetMapping("/trips")
    @Operation(summary = "Tìm kiếm chuyến xe & So sánh giá đa nguồn",
               description = "Tìm chuyến xe theo Điểm đi (Mã/Tên/Viết tắt như SGN, Sài Gòn, TPHCM), Điểm đến (DLT, Đà Lạt), Ngày đi, Lọc giá vé, Loại xe, Nhà xe và Khung giờ.")
    public ResponseEntity<SearchTripResponseDto> searchTrips(
            @RequestParam(required = false, defaultValue = "SGN") String origin,
            @RequestParam(required = false, defaultValue = "DLT") String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String operatorCode,
            @RequestParam(required = false) String vehicleTypeCode,
            @RequestParam(required = false) String timeRange,
            @RequestParam(required = false, defaultValue = "RECOMMENDED") String sortBy,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size
    ) {
        SearchTripRequestDto request = new SearchTripRequestDto(
                origin, destination, departureDate, minPrice, maxPrice,
                operatorCode, vehicleTypeCode, timeRange, sortBy, page, size
        );

        SearchTripResponseDto response = searchTripService.searchTrips(request);
        return ResponseEntity.ok(response);
    }
}
