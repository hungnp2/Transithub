package com.transithub.booking.controller;

import com.transithub.booking.dto.BookingResponseDto;
import com.transithub.booking.dto.CreateBookingRequestDto;
import com.transithub.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "6. API Đặt Vé Chính Thức (Core Booking)", description = "API Xác nhận Tạo đơn Đặt vé & Tra cứu Vé đã đặt")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Tạo Đơn Đặt Vé Chính Thức", description = "Xác nhận tạo đơn đặt vé từ Token giữ ghế hợp lệ (holdToken), sinh mã Đơn đặt vé (Booking Code)")
    public ResponseEntity<BookingResponseDto> createBooking(@Valid @RequestBody CreateBookingRequestDto request) {
        BookingResponseDto response = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{bookingCode}")
    @Operation(summary = "Tra cứu Thông tin Đơn Đặt Vé", description = "Lấy chi tiết đơn đặt vé theo Mã đơn hàng (VD: THB-20260819-9812)")
    public ResponseEntity<BookingResponseDto> getBookingByCode(@PathVariable String bookingCode) {
        BookingResponseDto response = bookingService.getBookingByCode(bookingCode);
        return ResponseEntity.ok(response);
    }
}
