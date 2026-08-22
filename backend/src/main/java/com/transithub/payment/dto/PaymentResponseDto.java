package com.transithub.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PaymentResponseDto(
        @Schema(description = "ID giao dịch thanh toán", example = "1")
        Long id,

        @Schema(description = "Mã đơn đặt vé", example = "THB-20260819-9821")
        String bookingCode,

        @Schema(description = "Cổng thanh toán", example = "VNPAY")
        String provider,

        @Schema(description = "Mã giao dịch từ cổng thanh toán", example = "VNP12345678")
        String providerTxnId,

        @Schema(description = "Idempotency key cho giao dịch", example = "PAY-THB-20260819-9821-VNPAY-1700000000")
        String idempotencyKey,

        @Schema(description = "Số tiền thanh toán", example = "600000.00")
        BigDecimal amount,

        @Schema(description = "Trạng thái thanh toán", example = "INITIATED")
        String status,

        @Schema(description = "URL chuyển hướng đến sandbox gateway", example = "http://localhost:8080/api/v1/payments/sandbox-gateway?id=1")
        String paymentUrl,

        @Schema(description = "Thời gian khởi tạo", example = "2026-08-20T14:50:00Z")
        OffsetDateTime createdAt
) {
}
