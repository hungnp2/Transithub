package com.transithub.trip.controller;

import com.transithub.trip.dto.TripResponse;
import com.transithub.trip.repository.TripRepository;
import com.transithub.trip.repository.TripStopPointRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trips")
@Tag(name = "3. API Chuyến Xe & Tìm Kiếm", description = "Các API truy vấn danh sách chuyến xe chuẩn đã được gộp từ nhiều nguồn cào")
public class TripController {

    private final TripRepository tripRepository;
    private final TripStopPointRepository stopPointRepository;

    public TripController(TripRepository tripRepository, TripStopPointRepository stopPointRepository) {
        this.tripRepository = tripRepository;
        this.stopPointRepository = stopPointRepository;
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách tất cả các chuyến xe", description = "Trả về danh sách chuyến xe chuẩn kèm Tên Nhà Xe, Điểm Đi, Điểm Đến và Danh sách Điểm Đón / Điểm Trả (stopPoints)")
    public ResponseEntity<List<TripResponse>> getAllTrips() {
        var trips = tripRepository.findAll();
        var response = trips.stream().map(t -> TripResponse.fromEntity(t, stopPointRepository.findByTripId(t.getId()))).toList();
        return ResponseEntity.ok(response);
    }
}
