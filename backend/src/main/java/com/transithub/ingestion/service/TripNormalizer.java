package com.transithub.ingestion.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.location.dto.LocationResponse;
import com.transithub.location.entity.Location;
import com.transithub.location.repository.LocationRepository;
import com.transithub.location.service.LocationService;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.route.entity.Route;
import com.transithub.route.repository.RouteRepository;
import com.transithub.trip.entity.VehicleType;
import com.transithub.trip.repository.VehicleTypeRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Component
public class TripNormalizer {

    private final LocationService locationService;
    private final LocationRepository locationRepository;
    private final TransportOperatorRepository operatorRepository;
    private final RouteRepository routeRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    public TripNormalizer(LocationService locationService,
                          LocationRepository locationRepository,
                          TransportOperatorRepository operatorRepository,
                          RouteRepository routeRepository,
                          VehicleTypeRepository vehicleTypeRepository) {
        this.locationService = locationService;
        this.locationRepository = locationRepository;
        this.operatorRepository = operatorRepository;
        this.routeRepository = routeRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
    }

    @Transactional
    public NormalizedTripResult normalize(RawTripDto raw) {
        // 1. Resolve Origin Location
        Location origin = resolveLocation(raw.originRaw());

        // 2. Resolve Destination Location
        Location destination = resolveLocation(raw.destinationRaw());

        // 3. Dynamically Resolve or Create Transport Operator
        TransportOperator operator = resolveOperator(raw.operatorCode());

        // 4. Resolve or Create Route
        Route route = routeRepository.findByOriginLocationCodeAndDestinationLocationCode(origin.getCode(), destination.getCode())
                .orElseGet(() -> {
                    Route newRoute = new Route();
                    newRoute.setOriginLocation(origin);
                    newRoute.setDestinationLocation(destination);
                    newRoute.setDistanceKm(new BigDecimal("300.00"));
                    newRoute.setEstimatedDurationMinutes(360);
                    return routeRepository.save(newRoute);
                });

        // 5. Parse Vehicle Type Entity
        VehicleType vehicleType = resolveVehicleType(raw.vehicleTypeRaw());

        // 6. Convert LocalDateTime to OffsetDateTime (Asia/Ho_Chi_Minh)
        OffsetDateTime departureTime = raw.departureTime().atZone(VIETNAM_ZONE).toOffsetDateTime();
        OffsetDateTime arrivalTime = raw.arrivalTime().atZone(VIETNAM_ZONE).toOffsetDateTime();

        return new NormalizedTripResult(
                operator,
                origin,
                destination,
                route,
                departureTime,
                arrivalTime,
                raw.price(),
                vehicleType,
                raw.totalSeats() != null ? raw.totalSeats() : (vehicleType != null ? vehicleType.getDefaultSeats() : 40)
        );
    }

    private VehicleType resolveVehicleType(String rawVehicle) {
        String code = "SLEEPER";
        if (rawVehicle != null) {
            String lower = rawVehicle.toLowerCase();
            if (lower.contains("cabin")) {
                code = "CABIN";
            } else if (lower.contains("limousine") || lower.contains("vip")) {
                code = "LIMOUSINE";
            } else if (lower.contains("ghế") || lower.contains("seat")) {
                code = "SEATER";
            }
        }
        final String finalCode = code;
        return vehicleTypeRepository.findByCode(finalCode)
                .orElseGet(() -> vehicleTypeRepository.findByCode("SLEEPER").orElse(null));
    }

    private TransportOperator resolveOperator(String rawOperatorName) {
        if (rawOperatorName == null || rawOperatorName.isBlank()) {
            return operatorRepository.findByOperatorCode("FUTA")
                    .orElseGet(() -> operatorRepository.findAll().stream().findFirst()
                            .orElseThrow(() -> new ResourceNotFoundException("No operators found")));
        }

        var byName = operatorRepository.findByNameIgnoreCase(rawOperatorName);
        if (byName.isPresent()) return byName.get();

        String unaccented = Normalizer.normalize(rawOperatorName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("Đ", "D").replace("đ", "d");
        String cleanCode = unaccented.toUpperCase()
                .replaceAll("[^A-Z0-9]", "_")
                .replaceAll("_+", "_");
        if (cleanCode.startsWith("_")) cleanCode = cleanCode.substring(1);
        if (cleanCode.endsWith("_")) cleanCode = cleanCode.substring(0, cleanCode.length() - 1);
        if (cleanCode.isBlank()) cleanCode = "PARTNER_BUS";

        final String finalCode = cleanCode;

        return operatorRepository.findByOperatorCode(finalCode)
                .orElseGet(() -> {
                    TransportOperator newOp = new TransportOperator();
                    newOp.setOperatorCode(finalCode);
                    newOp.setName(rawOperatorName);
                    newOp.setPhone("1900 6067");
                    newOp.setRating(new BigDecimal("4.50"));
                    newOp.setActive(true);
                    return operatorRepository.save(newOp);
                });
    }

    private Location resolveLocation(String rawLocation) {
        List<LocationResponse> matches = locationService.searchLocations(rawLocation);
        if (!matches.isEmpty()) {
            return locationRepository.findById(matches.get(0).id())
                    .orElseThrow(() -> new ResourceNotFoundException("Location ID not found: " + matches.get(0).id()));
        }
        return locationRepository.findByCode("SGN")
                .orElseThrow(() -> new ResourceNotFoundException("Default location SGN not found"));
    }
}
