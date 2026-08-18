package com.transithub.ingestion.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RawTripDto(
        String sourceCode,
        String sourceTripId,
        String operatorCode,
        String originRaw,
        String destinationRaw,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal price,
        String vehicleTypeRaw,
        Integer totalSeats,
        String rawPayload
) {}
