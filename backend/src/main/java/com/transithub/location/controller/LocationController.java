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
@Tag(name = "Location API", description = "Endpoints for retrieving and searching Vietnam transport locations & aliases")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    @Operation(summary = "Get all locations", description = "Retrieves all 63 Vietnam provinces and major transport hubs")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @GetMapping("/search")
    @Operation(summary = "Search locations", description = "Search locations by query string matching name, province, code, or alias (e.g. Sài Gòn, TPHCM, Mũi Né...)")
    public ResponseEntity<List<LocationResponse>> searchLocations(
            @Parameter(description = "Search keyword (e.g. 'Sài Gòn', 'tphcm', 'Sapa', 'Đà Lạt')")
            @RequestParam(name = "q", required = false) String query) {
        return ResponseEntity.ok(locationService.searchLocations(query));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get location by code", description = "Retrieve a single location detail by 3-letter code (e.g. SGN, HAN, DLT)")
    public ResponseEntity<LocationResponse> getLocationByCode(
            @Parameter(description = "3-letter location code", example = "SGN")
            @PathVariable("code") String code) {
        return ResponseEntity.ok(locationService.getLocationByCode(code));
    }
}
