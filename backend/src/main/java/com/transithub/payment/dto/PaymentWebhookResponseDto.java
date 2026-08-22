package com.transithub.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record PaymentWebhookResponseDto(
        @Schema(description = "Kết quả xử lý webhook", example = "true")
        boolean success,

        @Schema(description = "Thông báo kết quả", example = "Webhook processed successfully (or idempotent response)")
        String message,

        @Schema(description = "Trạng thái đơn hàng sau xử lý", example = "PAID")
        String bookingStatus,

        @Schema(description = "Trạng thái giao dịch thanh toán", example = "SUCCESS")
        String paymentStatus,

        @Schema(description = "Mã đơn hàng", example = "THB-20260819-9821")
        String bookingCode
) {
}
