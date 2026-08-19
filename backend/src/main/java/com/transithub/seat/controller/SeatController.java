package com.transithub.seat.controller;

import com.transithub.seat.dto.SeatHoldRequestDto;
import com.transithub.seat.dto.SeatHoldResponseDto;
import com.transithub.seat.dto.SeatResponseDto;
import com.transithub.seat.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seats")
@Tag(name = "5. API Sơ Đồ Ghế & Giữ Ghế Thời Gian Thực", description = "API Truy vấn Sơ đồ Ghế, Giữ chỗ 10 phút chống trùng vé (Optimistic Locking)")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping("/map/{tripId}")
    @Operation(summary = "Lấy Sơ đồ Ghế & Trạng thái Thời gian Thực", description = "Trả về danh sách tất cả các ghế của chuyến xe kèm trạng thái (AVAILABLE, HELD, BOOKED)")
    public ResponseEntity<List<SeatResponseDto>> getSeatMap(@PathVariable String tripId) {
        List<SeatResponseDto> seatMap = seatService.getSeatMap(tripId);
        return ResponseEntity.ok(seatMap);
    }

    @PostMapping("/hold")
    @Operation(summary = "Giữ ghế Thời gian Thực (10 phút)", description = "Khóa tạm thời các ghế được chọn trong 10 phút để khách nhập thông tin. Tự động giải phóng nếu quá 10 phút.")
    public ResponseEntity<SeatHoldResponseDto> holdSeats(@Valid @RequestBody SeatHoldRequestDto request) {
        SeatHoldResponseDto response = seatService.holdSeats(request);
        return ResponseEntity.ok(response);
    }
}
