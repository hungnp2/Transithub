package com.transithub.ingestion.dto;

import com.transithub.ingestion.entity.ExternalTrip;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ExternalTripResponse(
        Long id,
        Long sourceId,
        String sourceName,
        String sourceTripId,
        Long normalizedTripId,
        BigDecimal rawPrice,
        String dataFreshnessStatus,
        OffsetDateTime lastCrawledAt
) {
    public static ExternalTripResponse fromEntity(ExternalTrip entity) {
        return new ExternalTripResponse(
                entity.getId(),
                entity.getSource() != null ? entity.getSource().getId() : null,
                entity.getSource() != null ? entity.getSource().getName() : null,
                entity.getSourceTripId(),
                entity.getNormalizedTrip() != null ? entity.getNormalizedTrip().getId() : null,
                entity.getRawPrice(),
                entity.getDataFreshnessStatus(),
                entity.getLastCrawledAt()
        );
    }
}
