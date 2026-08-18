package com.transithub.ingestion.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.ingestion.entity.DataSource;
import com.transithub.ingestion.entity.ExternalTrip;
import com.transithub.ingestion.entity.TripPriceHistory;
import com.transithub.ingestion.repository.DataSourceRepository;
import com.transithub.ingestion.repository.ExternalTripRepository;
import com.transithub.ingestion.repository.TripPriceHistoryRepository;
import com.transithub.seat.entity.Seat;
import com.transithub.seat.repository.SeatRepository;
import com.transithub.trip.entity.Trip;
import com.transithub.trip.entity.TripStopPoint;
import com.transithub.trip.repository.TripRepository;
import com.transithub.trip.repository.TripStopPointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class DedupService {

    private final DataSourceRepository dataSourceRepository;
    private final ExternalTripRepository externalTripRepository;
    private final TripPriceHistoryRepository priceHistoryRepository;
    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final TripStopPointRepository stopPointRepository;
    private final com.transithub.ingestion.repository.CrawlerRouteRepository crawlerRouteRepository;
    private final com.transithub.ingestion.repository.CrawlerSourceRouteRepository crawlerSourceRouteRepository;
    private final com.transithub.ingestion.repository.TripOfferRepository tripOfferRepository;

    public DedupService(DataSourceRepository dataSourceRepository,
                        ExternalTripRepository externalTripRepository,
                        TripPriceHistoryRepository priceHistoryRepository,
                        TripRepository tripRepository,
                        SeatRepository seatRepository,
                        TripStopPointRepository stopPointRepository,
                        com.transithub.ingestion.repository.CrawlerRouteRepository crawlerRouteRepository,
                        com.transithub.ingestion.repository.CrawlerSourceRouteRepository crawlerSourceRouteRepository,
                        com.transithub.ingestion.repository.TripOfferRepository tripOfferRepository) {
        this.dataSourceRepository = dataSourceRepository;
        this.externalTripRepository = externalTripRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.stopPointRepository = stopPointRepository;
        this.crawlerRouteRepository = crawlerRouteRepository;
        this.crawlerSourceRouteRepository = crawlerSourceRouteRepository;
        this.tripOfferRepository = tripOfferRepository;
    }

    public ExternalTrip processIngestion(RawTripDto raw, NormalizedTripResult normalized) {
        DataSource dataSource = dataSourceRepository.findByCode(raw.sourceCode())
                .orElseGet(() -> dataSourceRepository.findByCode("PROVIDER_B")
                        .orElseThrow(() -> new ResourceNotFoundException("DataSource not found with code: " + raw.sourceCode())));

        // 1. Hard Deduplication: Check if ExternalTrip already ingested
        Optional<ExternalTrip> existingExternalOpt = externalTripRepository
                .findBySourceCodeAndSourceTripId(dataSource.getCode(), raw.sourceTripId());

        if (existingExternalOpt.isPresent()) {
            ExternalTrip existingExternal = existingExternalOpt.get();
            if (raw.price().compareTo(existingExternal.getRawPrice()) != 0) {
                BigDecimal oldPrice = existingExternal.getRawPrice();
                existingExternal.setRawPrice(raw.price());
                externalTripRepository.save(existingExternal);
                recordPriceHistory(existingExternal, oldPrice, raw.price(), "Ingestion price update");
            }
            return existingExternal;
        }

        // 2. Soft Deduplication / Canonical Trip Merging
        Trip canonicalTrip = findOrCreateCanonicalTrip(normalized);

        // 3. Save ExternalTrip record
        ExternalTrip externalTrip = new ExternalTrip();
        externalTrip.setSource(dataSource);
        externalTrip.setSourceTripId(raw.sourceTripId());
        externalTrip.setNormalizedTrip(canonicalTrip);
        externalTrip.setRawPrice(raw.price());
        externalTrip.setRawPayload(raw.rawPayload());
        ExternalTrip savedExternal = externalTripRepository.save(externalTrip);

        // 4. Initial Price History Record
        recordPriceHistory(savedExternal, null, raw.price(), "Initial ingestion");

        // 5. Auto Register/Update CrawlerRoute & CrawlerSourceRoute & TripOffer
        String depCode = normalized.originLocation().getCode();
        String destCode = normalized.destinationLocation().getCode();

        crawlerRouteRepository.findByDepartureCodeAndDestinationCode(depCode, destCode)
                .orElseGet(() -> {
                    var newCr = new com.transithub.ingestion.entity.CrawlerRoute();
                    newCr.setDepartureCode(depCode);
                    newCr.setDepartureName(normalized.originLocation().getName());
                    newCr.setDestinationCode(destCode);
                    newCr.setDestinationName(normalized.destinationLocation().getName());
                    newCr.setRegion("AUTO_DISCOVERED");
                    newCr.setPriority(1);
                    newCr.setStatus("ACTIVE");
                    return crawlerRouteRepository.save(newCr);
                });

        crawlerSourceRouteRepository.findBySourceCodeAndDepartureCodeAndDestinationCode(
                dataSource.getCode(), depCode, destCode
        ).orElseGet(() -> {
            var newCsr = new com.transithub.ingestion.entity.CrawlerSourceRoute();
            newCsr.setSource(dataSource);
            newCsr.setDepartureCode(depCode);
            newCsr.setDestinationCode(destCode);
            newCsr.setPriority(1);
            newCsr.setStatus("ACTIVE");
            return crawlerSourceRouteRepository.save(newCsr);
        });

        tripOfferRepository.findBySourceCodeAndSourceTripId(dataSource.getCode(), raw.sourceTripId())
                .orElseGet(() -> {
                    var newOffer = new com.transithub.ingestion.entity.TripOffer();
                    newOffer.setTrip(canonicalTrip);
                    newOffer.setSource(dataSource);
                    newOffer.setSourceTripId(raw.sourceTripId());
                    newOffer.setPrice(raw.price());
                    newOffer.setStatus("ACTIVE");
                    return tripOfferRepository.save(newOffer);
                });

        return savedExternal;
    }

    private Trip findOrCreateCanonicalTrip(NormalizedTripResult normalized) {
        Optional<Trip> existingTripOpt = tripRepository
                .findByRouteIdAndDepartureTimeBetween(
                        normalized.route().getId(),
                        normalized.departureTime().minusMinutes(5),
                        normalized.departureTime().plusMinutes(5)
                ).stream()
                .filter(t -> t.getOperator().getOperatorCode().equals(normalized.operator().getOperatorCode())
                        && t.getVehicleType().getCode().equalsIgnoreCase(normalized.vehicleType().getCode()))
                .findFirst();

        if (existingTripOpt.isPresent()) {
            Trip trip = existingTripOpt.get();
            if (normalized.price().compareTo(trip.getBasePrice()) < 0) {
                trip.setBasePrice(normalized.price());
                tripRepository.save(trip);
            }
            return trip;
        }

        // Create short, elegant tripId e.g. TRIP-202608190500
        String formattedTime = normalized.departureTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        String tripId = "TRIP-" + formattedTime;
        int counter = 1;
        while (tripRepository.findByTripId(tripId).isPresent()) {
            tripId = "TRIP-" + formattedTime + "-" + counter++;
        }

        Trip newTrip = new Trip();
        newTrip.setTripId(tripId);
        newTrip.setRoute(normalized.route());
        newTrip.setOperator(normalized.operator());
        newTrip.setDepartureTime(normalized.departureTime());
        newTrip.setArrivalTime(normalized.arrivalTime());
        newTrip.setBasePrice(normalized.price());
        newTrip.setVehicleType(normalized.vehicleType());
        newTrip.setTotalSeats(normalized.totalSeats() != null ? normalized.totalSeats() : 34);
        newTrip.setStatus("SCHEDULED");

        Trip savedTrip = tripRepository.save(newTrip);

        // Auto-generate Seats & Stop Points for the new Trip
        generateSeatsForTrip(savedTrip, newTrip.getTotalSeats());
        generateStopPointsForTrip(savedTrip, normalized);

        return savedTrip;
    }

    private void generateSeatsForTrip(Trip trip, Integer totalSeats) {
        int seatsToCreate = (totalSeats != null && totalSeats > 0) ? totalSeats : 28;
        for (int i = 1; i <= seatsToCreate; i++) {
            Seat seat = new Seat();
            seat.setTrip(trip);
            seat.setSeatCode((i <= 14 ? "A" : "B") + (i <= 14 ? i : i - 14));
            seat.setStatus("AVAILABLE");
            seatRepository.save(seat);
        }
    }

    private void generateStopPointsForTrip(Trip trip, NormalizedTripResult normalized) {
        // Pickup Point (Điểm Đón)
        TripStopPoint pickup = new TripStopPoint();
        pickup.setTrip(trip);
        pickup.setStopType("PICKUP");
        pickup.setStopName("Bến xe " + normalized.originLocation().getName());
        pickup.setAddress("Trạm đón trung tâm " + normalized.originLocation().getName());
        pickup.setStopTime(normalized.departureTime());
        pickup.setLocation(normalized.originLocation());
        stopPointRepository.save(pickup);

        // Dropoff Point (Điểm Trả)
        TripStopPoint dropoff = new TripStopPoint();
        dropoff.setTrip(trip);
        dropoff.setStopType("DROPOFF");
        dropoff.setStopName("Bến xe " + normalized.destinationLocation().getName());
        dropoff.setAddress("Trạm trả trung tâm " + normalized.destinationLocation().getName());
        dropoff.setStopTime(normalized.arrivalTime());
        dropoff.setLocation(normalized.destinationLocation());
        stopPointRepository.save(dropoff);
    }

    private void recordPriceHistory(ExternalTrip externalTrip, BigDecimal oldPrice, BigDecimal newPrice, String changeReason) {
        TripPriceHistory history = new TripPriceHistory();
        history.setTrip(externalTrip.getNormalizedTrip());
        history.setSource(externalTrip.getSource());
        history.setPrice(newPrice);
        history.setObservedAt(java.time.OffsetDateTime.now());
        priceHistoryRepository.save(history);
    }
}
