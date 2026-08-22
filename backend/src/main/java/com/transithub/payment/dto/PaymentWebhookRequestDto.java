package com.transithub.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentWebhookRequestDto(
        @Schema(description = "Cổng thanh toán gửi webhook", example = "VNPAY")
        @NotBlank(message = "Provider không được để trống")
        String provider,

        @Schema(description = "Mã giao dịch từ cổng thanh toán", example = "VNP12345678")
        @NotBlank(message = "providerTxnId không được để trống")
        String providerTxnId,

        @Schema(description = "Idempotency key duy nhất cho sự kiện này", example = "PAY-THB-20260819-9821-VNPAY-1700000000")
        @NotBlank(message = "idempotencyKey không được để trống")
        String idempotencyKey,

        @Schema(description = "Mã đơn hàng", example = "THB-20260819-9821")
        @NotBlank(message = "bookingCode không được để trống")
        String bookingCode,

        @Schema(description = "Số tiền thanh toán", example = "600000.00")
        @NotNull(message = "amount không được để trống")
        @Positive(message = "amount phải lớn hơn 0")
        BigDecimal amount,

        @Schema(description = "Trạng thái giao dịch từ gateway", example = "SUCCESS", allowableValues = {"SUCCESS", "FAILED"})
        @NotBlank(message = "status không được để trống")
        String status,

        @Schema(description = "Chữ ký bảo mật / checksum (mô phỏng sandbox)", example = "sha256_mock_signature_abc123")
        String signature
) {
}
