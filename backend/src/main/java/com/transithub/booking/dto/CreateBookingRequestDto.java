package com.transithub.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO Yêu cầu Tạo đơn đặt vé xe chính thức")
public record CreateBookingRequestDto(
        @Schema(description = "Mã chuyến xe", example = "TRIP-202608200800", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "tripId không được để trống")
        String tripId,

        @Schema(description = "Token giữ chỗ hợp lệ từ bước trước", example = "HOLD-SESSION-987654-202608191400", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "holdToken không được để trống")
        String holdToken,

        @Schema(description = "Họ và tên hành khách", example = "Nguyễn Văn A", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Họ tên hành khách không được để trống")
        String passengerName,

        @Schema(description = "Số điện thoại nhận thông tin vé", example = "0901234567", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Số điện thoại không được để trống")
        String passengerPhone,

        @Schema(description = "Email nhận vé điện tử", example = "nguyenvana@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @Email(message = "Email không đúng định dạng")
        @NotBlank(message = "Email không được để trống")
        String passengerEmail
) {}
