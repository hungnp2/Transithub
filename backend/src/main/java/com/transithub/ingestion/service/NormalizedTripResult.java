package com.transithub.ingestion.service;

import com.transithub.location.entity.Location;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.route.entity.Route;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record NormalizedTripResult(
        TransportOperator operator,
        Location originLocation,
        Location destinationLocation,
        Route route,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        BigDecimal price,
        com.transithub.trip.entity.VehicleType vehicleType,
        Integer totalSeats
) {}
