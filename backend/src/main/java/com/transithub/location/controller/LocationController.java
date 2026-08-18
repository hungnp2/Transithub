package com.transithub.location.controller;

import com.transithub.location.dto.LocationResponse;
import com.transithub.location.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@Tag(name = "1. API Quản lý Địa Điểm & Tỉnh Thành", description = "Các API tra cứu 63 tỉnh thành Việt Nam và tìm kiếm theo biệt danh/tên gọi thông minh")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    @Operation(summary = "Lấy tất cả danh sách địa điểm", description = "Trả về danh sách 63 tỉnh thành và các điểm giao thông chính ở Việt Nam")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm địa điểm thông minh", description = "Tìm kiếm theo từ khóa biệt danh/tên dân dã (VD: 'Sài Gòn', 'TPHCM', 'Mũi Né', 'Phong Nha', 'Đất Cảng', 'Bãi Cháy'...)")
    public ResponseEntity<List<LocationResponse>> searchLocations(
            @Parameter(description = "Từ khóa tìm kiếm (VD: 'Sài Gòn', 'Đà Lạt', 'Sapa')")
            @RequestParam(name = "q", required = false) String query) {
        return ResponseEntity.ok(locationService.searchLocations(query));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Lấy chi tiết địa điểm theo mã ISO", description = "Truy vấn địa điểm bằng mã 3 ký tự (VD: SGN, HAN, DLT, DAD)")
    public ResponseEntity<LocationResponse> getLocationByCode(
            @Parameter(description = "Mã địa điểm 3 ký tự", example = "SGN")
            @PathVariable("code") String code) {
        return ResponseEntity.ok(locationService.getLocationByCode(code));
    }
}
