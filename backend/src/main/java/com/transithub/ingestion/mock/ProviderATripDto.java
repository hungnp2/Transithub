package com.transithub.ingestion.mock;

import java.math.BigDecimal;

public record ProviderATripDto(
        String providerTripId,
        String operatorCode,
        String originName,
        String destinationName,
        String departureTime,
        String arrivalTime,
        BigDecimal price,
        String busType,
        Integer totalSeats
) {}
