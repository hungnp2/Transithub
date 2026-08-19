package com.transithub.search.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.ingestion.entity.TripOffer;
import com.transithub.ingestion.repository.TripOfferRepository;
import com.transithub.location.entity.Location;
import com.transithub.location.entity.LocationAlias;
import com.transithub.location.repository.LocationAliasRepository;
import com.transithub.location.repository.LocationRepository;
import com.transithub.route.repository.RouteRepository;
import com.transithub.search.dto.SearchTripItemResponseDto;
import com.transithub.search.dto.SearchTripRequestDto;
import com.transithub.search.dto.SearchTripResponseDto;
import com.transithub.search.dto.TripOfferDto;
import com.transithub.seat.repository.SeatRepository;
import com.transithub.trip.dto.TripResponse;
import com.transithub.trip.entity.Trip;
import com.transithub.trip.repository.TripRepository;
import com.transithub.trip.repository.TripStopPointRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SearchTripService {

    private final LocationRepository locationRepository;
    private final LocationAliasRepository locationAliasRepository;
    private final RouteRepository routeRepository;
    private final TripRepository tripRepository;
    private final TripOfferRepository tripOfferRepository;
    private final SeatRepository seatRepository;
    private final TripStopPointRepository stopPointRepository;
    private final SmartRankingService smartRankingService;

    public SearchTripService(LocationRepository locationRepository,
                             LocationAliasRepository locationAliasRepository,
                             RouteRepository routeRepository,
                             TripRepository tripRepository,
                             TripOfferRepository tripOfferRepository,
                             SeatRepository seatRepository,
                             TripStopPointRepository stopPointRepository,
                             SmartRankingService smartRankingService) {
        this.locationRepository = locationRepository;
        this.locationAliasRepository = locationAliasRepository;
        this.routeRepository = routeRepository;
        this.tripRepository = tripRepository;
        this.tripOfferRepository = tripOfferRepository;
        this.seatRepository = seatRepository;
        this.stopPointRepository = stopPointRepository;
        this.smartRankingService = smartRankingService;
    }

    @Cacheable(value = "tripSearchCache", key = "#request.origin() + '_' + #request.destination() + '_' + #request.departureDate() + '_' + #request.getValidSortBy() + '_' + #request.getValidPage()", unless = "#result == null")
    public SearchTripResponseDto searchTrips(SearchTripRequestDto request) {
        // 1. Resolve Origin Location via Code/Name/Alias
        Location originLoc = resolveLocation(request.origin());
        Location destLoc = resolveLocation(request.destination());

        if (originLoc == null || destLoc == null) {
            return new SearchTripResponseDto(0, 0, request.getValidPage(), request.getValidSize(),
                    request.origin() != null ? request.origin() : "N/A",
                    request.destination() != null ? request.destination() : "N/A",
                    Collections.emptyList());
        }

        // 2. Resolve Departure Date Range
        LocalDate searchDate = request.departureDate() != null ? request.departureDate() : LocalDate.now();
        OffsetDateTime startOfDay = searchDate.atStartOfDay().atOffset(ZoneOffset.ofHours(7));
        OffsetDateTime endOfDay = searchDate.atTime(23, 59, 59).atOffset(ZoneOffset.ofHours(7));

        // 3. Find Candidate Trips from DB
        List<Trip> candidateTrips = tripRepository.findAll().stream()
                .filter(t -> t.getRoute() != null
                        && t.getRoute().getOriginLocation().getCode().equals(originLoc.getCode())
                        && t.getRoute().getDestinationLocation().getCode().equals(destLoc.getCode()))
                .filter(t -> t.getDepartureTime() != null
                        && !t.getDepartureTime().isBefore(startOfDay)
                        && !t.getDepartureTime().isAfter(endOfDay))
                .toList();

        // 4. Calculate Average Route Price for Smart Ranking
        BigDecimal avgRoutePrice = candidateTrips.isEmpty() ? BigDecimal.ZERO : candidateTrips.stream()
                .map(Trip::getBasePrice)
                .filter(p -> p != null && p.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, candidateTrips.size())), 2, RoundingMode.HALF_UP);

        // 5. Build Enriched Search Items
        List<SearchTripItemResponseDto> enrichedItems = new ArrayList<>();

        for (Trip trip : candidateTrips) {
            // Apply Operator Filter
            if (request.operatorCode() != null && !request.operatorCode().isBlank()) {
                if (trip.getOperator() == null || !trip.getOperator().getOperatorCode().equalsIgnoreCase(request.operatorCode())) {
                    continue;
                }
            }

            // Apply Vehicle Type Filter
            if (request.vehicleTypeCode() != null && !request.vehicleTypeCode().isBlank()) {
                if (trip.getVehicleType() == null || !trip.getVehicleType().getCode().equalsIgnoreCase(request.vehicleTypeCode())) {
                    continue;
                }
            }

            // Apply Time Range Filter (MORNING: 0-12h, AFTERNOON: 12-18h, EVENING: 18-24h)
            if (request.timeRange() != null && !request.timeRange().isBlank()) {
                int hour = trip.getDepartureTime().getHour();
                String range = request.timeRange().toUpperCase();
                if ("MORNING".equals(range) && (hour < 0 || hour >= 12)) continue;
                if ("AFTERNOON".equals(range) && (hour < 12 || hour >= 18)) continue;
                if ("EVENING".equals(range) && (hour < 18 || hour > 23)) continue;
            }

            // Fetch Multi-Source Offers from trip_offer
            List<TripOffer> offers = tripOfferRepository.findByTripId(trip.getId());
            BigDecimal minOfferPrice = trip.getBasePrice();

            if (!offers.isEmpty()) {
                BigDecimal lowest = offers.stream().map(TripOffer::getPrice).min(Comparator.naturalOrder()).orElse(trip.getBasePrice());
                if (lowest.compareTo(minOfferPrice) < 0) {
                    minOfferPrice = lowest;
                }
            }

            // Apply Price Range Filter
            if (request.minPrice() != null && minOfferPrice.compareTo(request.minPrice()) < 0) continue;
            if (request.maxPrice() != null && minOfferPrice.compareTo(request.maxPrice()) > 0) continue;

            final BigDecimal finalMinOfferPrice = minOfferPrice;
            List<TripOfferDto> offerDtos = offers.stream().map(o -> new TripOfferDto(
                    o.getSource() != null ? o.getSource().getCode() : "PARTNER",
                    o.getSource() != null ? o.getSource().getName() : "Partner Platform",
                    o.getSourceTripId(),
                    o.getPrice(),
                    buildBookingUrl(o.getSource() != null ? o.getSource().getCode() : "PARTNER", originLoc, destLoc),
                    o.getPrice().compareTo(finalMinOfferPrice) == 0
            )).toList();

            // Calculate Seats Available
            long availableSeats = seatRepository.countByTripIdAndStatus(trip.getId(), "AVAILABLE");
            int availableSeatsInt = (int) availableSeats;

            // Smart Ranking Score
            double score = smartRankingService.calculateScore(trip, minOfferPrice, availableSeatsInt, avgRoutePrice);

            // Stop Points
            var stopPoints = stopPointRepository.findByTripId(trip.getId());
            var stopPointDtos = stopPoints.stream().map(sp -> new TripResponse.StopPointResponse(
                    sp.getId(), sp.getStopType(), sp.getStopName(), sp.getAddress(), sp.getStopTime(),
                    sp.getLocation() != null ? sp.getLocation().getCode() : null
            )).toList();

            SearchTripItemResponseDto item = new SearchTripItemResponseDto(
                    trip.getTripId(),
                    trip.getOperator() != null ? trip.getOperator().getOperatorCode() : null,
                    trip.getOperator() != null ? trip.getOperator().getName() : null,
                    trip.getOperator() != null ? trip.getOperator().getRating() : new BigDecimal("4.50"),
                    originLoc.getCode(),
                    originLoc.getName(),
                    destLoc.getCode(),
                    destLoc.getName(),
                    trip.getDepartureTime(),
                    trip.getArrivalTime(),
                    trip.getBasePrice(),
                    minOfferPrice,
                    trip.getVehicleType() != null ? trip.getVehicleType().getCode() : null,
                    trip.getVehicleType() != null ? trip.getVehicleType().getName() : null,
                    trip.getTotalSeats(),
                    availableSeatsInt,
                    score,
                    offerDtos,
                    stopPointDtos
            );

            enrichedItems.add(item);
        }

        // 6. Sorting
        String sortBy = request.getValidSortBy();
        if ("PRICE_ASC".equalsIgnoreCase(sortBy)) {
            enrichedItems.sort(Comparator.comparing(SearchTripItemResponseDto::minOfferPrice));
        } else if ("PRICE_DESC".equalsIgnoreCase(sortBy)) {
            enrichedItems.sort(Comparator.comparing(SearchTripItemResponseDto::minOfferPrice).reversed());
        } else if ("DEPARTURE_TIME_ASC".equalsIgnoreCase(sortBy)) {
            enrichedItems.sort(Comparator.comparing(SearchTripItemResponseDto::departureTime));
        } else {
            // RECOMMENDED default sort
            enrichedItems.sort(Comparator.comparing(SearchTripItemResponseDto::recommendationScore).reversed());
        }

        // 7. Pagination
        int page = request.getValidPage();
        int size = request.getValidSize();
        int totalElements = enrichedItems.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<SearchTripItemResponseDto> pagedContent = enrichedItems.subList(fromIndex, toIndex);

        return new SearchTripResponseDto(
                totalElements,
                totalPages,
                page,
                size,
                originLoc.getName() + " (" + originLoc.getCode() + ")",
                destLoc.getName() + " (" + destLoc.getCode() + ")",
                pagedContent
        );
    }

    private Location resolveLocation(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) return null;
        String clean = rawInput.trim();

        // 1. Check exact location code match
        var byCode = locationRepository.findByCode(clean.toUpperCase());
        if (byCode.isPresent()) return byCode.get();

        // 2. Check exact location name match
        var byName = locationRepository.findByNameIgnoreCase(clean);
        if (byName.isPresent()) return byName.get();

        // 3. Check LocationAlias (normalized)
        String unaccented = java.text.Normalizer.normalize(clean, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("Đ", "D").replace("đ", "d").toLowerCase();

        return locationAliasRepository.findByNormalizedAlias(unaccented)
                .map(LocationAlias::getLocation)
                .orElseGet(() -> locationRepository.findAll().stream()
                        .filter(l -> l.getName().toLowerCase().contains(unaccented) || l.getCode().equalsIgnoreCase(clean))
                        .findFirst()
                        .orElse(null));
    }

    private String buildBookingUrl(String sourceCode, Location origin, Location destination) {
        String origSlug = slugify(origin.getName());
        String destSlug = slugify(destination.getName());

        if ("VEXERE".equalsIgnoreCase(sourceCode)) {
            return "https://vexere.com/vi-VN/ve-xe-khach-tu-" + origSlug + "-di-" + destSlug + ".html";
        } else if ("REDBUS".equalsIgnoreCase(sourceCode)) {
            return "https://www.redbus.vn/ve-xe-khach/tuyen-duong/" + origSlug + "-di-" + destSlug;
        } else if ("FUTABUS".equalsIgnoreCase(sourceCode)) {
            return "https://futabus.vn/ve-xe-khach-" + origSlug + "-di-" + destSlug;
        }
        return "https://transithub.vn/booking/" + origSlug + "-to-" + destSlug;
    }

    private String slugify(String text) {
        if (text == null) return "";
        String unaccented = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("Đ", "D").replace("đ", "d").toLowerCase();
        return unaccented.replaceAll("[^a-z0-9]", "-").replaceAll("-+", "-").replaceAll("^-|-$", "");
    }
}
