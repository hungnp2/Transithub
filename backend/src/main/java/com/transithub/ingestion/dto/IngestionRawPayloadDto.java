package com.transithub.ingestion.dto;

import java.math.BigDecimal;

public record IngestionRawPayloadDto(
        String sourceTripId,
        String operatorName,
        String originLocationRaw,
        String destinationLocationRaw,
        String departureTimeRaw,
        String arrivalTimeRaw,
        BigDecimal price,
        String vehicleTypeRaw,
        Integer totalSeats,
        String rawHtmlPayload
) {
}
