package com.transithub.trip.dto;

import com.transithub.trip.entity.Trip;
import com.transithub.trip.entity.TripStopPoint;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

public record TripResponse(
        Long id,
        String tripId,
        Long operatorDbId,
        String operatorCode,
        String operatorName,
        Long routeId,
        String originLocationCode,
        String originLocationName,
        String destinationLocationCode,
        String destinationLocationName,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        BigDecimal basePrice,
        String vehicleTypeCode,
        String vehicleTypeName,
        Integer totalSeats,
        String status,
        List<StopPointResponse> stopPoints
) {
    public record StopPointResponse(
            Long id,
            String stopType,
            String stopName,
            String address,
            OffsetDateTime stopTime,
            String locationCode
    ) {}

    public static TripResponse fromEntity(Trip entity) {
        return fromEntity(entity, Collections.emptyList());
    }

    public static TripResponse fromEntity(Trip entity, List<TripStopPoint> stopPoints) {
        var stopPointDtos = (stopPoints != null && !stopPoints.isEmpty()) ? stopPoints.stream().map(sp -> new StopPointResponse(
                sp.getId(),
                sp.getStopType(),
                sp.getStopName(),
                sp.getAddress(),
                sp.getStopTime(),
                sp.getLocation() != null ? sp.getLocation().getCode() : null
        )).toList() : Collections.<StopPointResponse>emptyList();

        return new TripResponse(
                entity.getId(),
                entity.getTripId(),
                entity.getOperator() != null ? entity.getOperator().getId() : null,
                entity.getOperator() != null ? entity.getOperator().getOperatorCode() : null,
                entity.getOperator() != null ? entity.getOperator().getName() : null,
                entity.getRoute() != null ? entity.getRoute().getId() : null,
                (entity.getRoute() != null && entity.getRoute().getOriginLocation() != null) ? entity.getRoute().getOriginLocation().getCode() : null,
                (entity.getRoute() != null && entity.getRoute().getOriginLocation() != null) ? entity.getRoute().getOriginLocation().getName() : null,
                (entity.getRoute() != null && entity.getRoute().getDestinationLocation() != null) ? entity.getRoute().getDestinationLocation().getCode() : null,
                (entity.getRoute() != null && entity.getRoute().getDestinationLocation() != null) ? entity.getRoute().getDestinationLocation().getName() : null,
                entity.getDepartureTime(),
                entity.getArrivalTime(),
                entity.getBasePrice(),
                entity.getVehicleType() != null ? entity.getVehicleType().getCode() : null,
                entity.getVehicleType() != null ? entity.getVehicleType().getName() : null,
                entity.getTotalSeats(),
                entity.getStatus(),
                stopPointDtos
        );
    }
}
