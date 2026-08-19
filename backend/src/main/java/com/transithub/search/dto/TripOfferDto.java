package com.transithub.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "DTO Danh sách Ưu đãi & Giá bán từ Sàn đối tác (VeXeRe, RedBus, FUTA...)")
public record TripOfferDto(
        @Schema(description = "Mã Nguồn Cào / Sàn Đối Tác (VEXERE, REDBUS, FUTABUS)", example = "REDBUS")
        String sourceCode,

        @Schema(description = "Tên Sàn Đối Tác", example = "RedBus.vn Official Web Scraper")
        String sourceName,

        @Schema(description = "Mã chuyến xe trên sàn đối tác", example = "REDBUS-SGN-DLT-1")
        String sourceTripId,

        @Schema(description = "Giá bán niêm yết trên sàn đối tác (VNĐ)", example = "290000")
        BigDecimal price,

        @Schema(description = "Đường dẫn đặt vé trực tiếp (Affiliate Booking URL)", example = "https://www.redbus.vn/ve-xe-khach/tuyen-duong/sai-gon-di-da-lat")
        String bookingUrl,

        @Schema(description = "Cờ báo giá vé rẻ nhất trên chuyến này", example = "true")
        boolean isBestPrice
) {}
