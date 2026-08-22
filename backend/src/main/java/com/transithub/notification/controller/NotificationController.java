package com.transithub.notification.controller;

import com.transithub.booking.entity.Booking;
import com.transithub.booking.repository.BookingRepository;
import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.notification.service.EmailNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Quản lý thông báo và vé điện tử qua Email")
public class NotificationController {

    private final EmailNotificationService emailNotificationService;
    private final BookingRepository bookingRepository;

    public NotificationController(EmailNotificationService emailNotificationService,
                                  BookingRepository bookingRepository) {
        this.emailNotificationService = emailNotificationService;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping(value = "/email/preview/{bookingCode}", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Xem trước mẫu Email vé điện tử (HTML) trên trình duyệt")
    public ResponseEntity<String> previewTicketHtml(@PathVariable String bookingCode) {
        String html = emailNotificationService.getTicketHtmlByBookingCode(bookingCode);
        return ResponseEntity.ok(html);
    }

    @PostMapping("/email/resend/{bookingCode}")
    @Operation(summary = "Gửi lại email xác nhận vé điện tử")
    public ResponseEntity<Map<String, Object>> resendConfirmationEmail(@PathVariable String bookingCode) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + bookingCode));

        boolean sent = emailNotificationService.sendBookingConfirmationEmail(booking);
        return ResponseEntity.ok(Map.of(
                "success", sent,
                "recipient", booking.getCustomerEmail(),
                "message", "Đã gửi email vé điện tử đến " + booking.getCustomerEmail() + " thành công!",
                "bookingCode", bookingCode,
                "previewUrl", "/api/v1/notifications/email/preview/" + bookingCode
        ));
    }
}

