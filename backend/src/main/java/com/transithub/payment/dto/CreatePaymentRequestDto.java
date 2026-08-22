package com.transithub.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreatePaymentRequestDto(
        @Schema(description = "Mã đơn hàng cần thanh toán", example = "THB-20260819-9821")
        @NotBlank(message = "Mã đơn hàng không được để trống")
        String bookingCode,

        @Schema(description = "Cổng thanh toán", example = "VNPAY", allowableValues = {"VNPAY", "MOMO", "STRIPE"})
        @NotBlank(message = "Cổng thanh toán không được để trống")
        @Pattern(regexp = "^(?i)(VNPAY|MOMO|STRIPE)$", message = "Cổng thanh toán chỉ hỗ trợ: VNPAY, MOMO, STRIPE")
        String provider,

        @Schema(description = "URL callback sau khi thanh toán", example = "http://localhost:5173/booking/confirmation")
        String returnUrl
) {
}
