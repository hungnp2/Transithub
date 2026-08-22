package com.transithub.seat.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.location.entity.Location;
import com.transithub.location.repository.LocationRepository;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.route.entity.Route;
import com.transithub.route.repository.RouteRepository;
import com.transithub.seat.dto.SeatHoldRequestDto;
import com.transithub.seat.dto.SeatHoldResponseDto;
import com.transithub.seat.dto.SeatResponseDto;
import com.transithub.seat.entity.Seat;
import com.transithub.seat.entity.SeatHold;
import com.transithub.seat.repository.SeatHoldRepository;
import com.transithub.seat.repository.SeatRepository;
import com.transithub.trip.entity.Trip;
import com.transithub.trip.entity.VehicleType;
import com.transithub.trip.repository.TripRepository;
import com.transithub.trip.repository.VehicleTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SeatService {

    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final SeatHoldRepository seatHoldRepository;
    private final RouteRepository routeRepository;
    private final LocationRepository locationRepository;
    private final TransportOperatorRepository operatorRepository;
    private final VehicleTypeRepository vehicleTypeRepository;

    public SeatService(TripRepository tripRepository,
                       SeatRepository seatRepository,
                       SeatHoldRepository seatHoldRepository,
                       RouteRepository routeRepository,
                       LocationRepository locationRepository,
                       TransportOperatorRepository operatorRepository,
                       VehicleTypeRepository vehicleTypeRepository) {
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.seatHoldRepository = seatHoldRepository;
        this.routeRepository = routeRepository;
        this.locationRepository = locationRepository;
        this.operatorRepository = operatorRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
    }

    public List<SeatResponseDto> getSeatMap(String tripId) {
        Trip trip = findTripByTripIdOrId(tripId);

        // Auto release expired holds first
        releaseExpiredHolds();

        List<Seat> seats = seatRepository.findByTrip(trip);
        if (seats.isEmpty()) {
            seats = initializeSeatsForTrip(trip);
        }

        return seats.stream().map(s -> new SeatResponseDto(
                s.getId(),
                s.getSeatCode(),
                s.getStatus(),
                s.getVersion()
        )).toList();
    }

    public SeatHoldResponseDto holdSeats(SeatHoldRequestDto request) {
        if (request.seatCodes() == null || request.seatCodes().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất 1 ghế để giữ chỗ!");
        }
        if (request.seatCodes().size() > 3) {
            throw new IllegalArgumentException("Mỗi lần giữ chỗ chỉ được chọn tối đa 3 ghế để tránh chiếm dụng chỗ!");
        }

        Trip trip = findTripByTripIdOrId(request.tripId());

        // 1. Cleanup any expired holds before holding new seats
        releaseExpiredHolds();

        List<Seat> existing = seatRepository.findByTrip(trip);
        if (existing.isEmpty()) {
            initializeSeatsForTrip(trip);
        }

        // 2. Validate & Hold Seats (Optimistic Locking via @Version on Seat)
        List<String> heldCodes = new ArrayList<>();
        BigDecimal seatPrice = trip.getBasePrice() != null ? trip.getBasePrice() : new BigDecimal("300000");
        BigDecimal totalAmount = BigDecimal.ZERO;

        String session = (request.sessionId() != null && !request.sessionId().isBlank())
                ? request.sessionId() : "SESS-" + System.currentTimeMillis();

        String holdToken = "HOLD-" + session + "-" + System.currentTimeMillis();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(10);

        for (String seatCode : request.seatCodes()) {
            Seat seat = findSeatByCodeOrNormalized(trip, seatCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghế " + seatCode + " trên chuyến " + request.tripId()));

            // Nếu ghế đang ở trạng thái HELD nhưng không có lượt giữ chỗ hợp lệ nào còn hạn, tự động giải phóng
            if ("HELD".equalsIgnoreCase(seat.getStatus())) {
                boolean hasActiveHold = seatHoldRepository.existsBySeatAndStatusAndExpiresAtAfter(seat, "HELD", OffsetDateTime.now());
                if (!hasActiveHold) {
                    seat.setStatus("AVAILABLE");
                }
            }

            if (!"AVAILABLE".equalsIgnoreCase(seat.getStatus())) {
                throw new IllegalStateException("Ghế " + seat.getSeatCode() + " hiện đã có người giữ hoặc đặt!");
            }

            // Update seat status to HELD (Optimistic Lock @Version kicks in here)
            seat.setStatus("HELD");
            seatRepository.save(seat);

            // Create SeatHold record
            SeatHold hold = SeatHold.builder()
                    .seat(seat)
                    .sessionId(holdToken)
                    .expiresAt(expiresAt)
                    .status("HELD")
                    .build();
            seatHoldRepository.save(hold);

            heldCodes.add(seat.getSeatCode());
            totalAmount = totalAmount.add(seatPrice);
        }


        return new SeatHoldResponseDto(
                holdToken,
                trip.getTripId(),
                heldCodes,
                expiresAt,
                totalAmount
        );
    }

    public List<Seat> initializeSeatsForTrip(Trip trip) {
        int totalSeats = (trip.getTotalSeats() != null && trip.getTotalSeats() > 0) ? trip.getTotalSeats() : 34;
        int half = (totalSeats + 1) / 2;
        List<Seat> created = new ArrayList<>();
        for (int i = 1; i <= totalSeats; i++) {
            String code = (i <= half ? "A" + i : "B" + (i - half));
            Seat seat = Seat.builder()
                    .trip(trip)
                    .seatCode(code)
                    .status("AVAILABLE")
                    .build();
            created.add(seatRepository.save(seat));
        }
        return created;
    }

    private java.util.Optional<Seat> findSeatByCodeOrNormalized(Trip trip, String seatCode) {
        var exact = seatRepository.findByTripAndSeatCode(trip, seatCode);
        if (exact.isPresent()) return exact;

        // Try padding or unpadding (e.g. A1 vs A01)
        if (seatCode.length() >= 2) {
            char prefix = Character.toUpperCase(seatCode.charAt(0));
            String numberPart = seatCode.substring(1);
            try {
                int num = Integer.parseInt(numberPart);
                String altCode1 = String.valueOf(prefix) + num;
                String altCode2 = String.valueOf(prefix) + String.format("%02d", num);

                var try1 = seatRepository.findByTripAndSeatCode(trip, altCode1);
                if (try1.isPresent()) return try1;

                var try2 = seatRepository.findByTripAndSeatCode(trip, altCode2);
                if (try2.isPresent()) return try2;
            } catch (NumberFormatException ignored) {}
        }

        // Auto-create valid seat code if not yet initialized
        if (seatCode != null && !seatCode.isBlank()) {
            Seat newSeat = Seat.builder()
                    .trip(trip)
                    .seatCode(seatCode.trim().toUpperCase())
                    .status("AVAILABLE")
                    .build();
            return java.util.Optional.of(seatRepository.save(newSeat));
        }

        return java.util.Optional.empty();
    }


    public void releaseExpiredHolds() {
        OffsetDateTime now = OffsetDateTime.now();
        List<SeatHold> expired = seatHoldRepository.findByStatusAndExpiresAtBefore("HELD", now);

        for (SeatHold hold : expired) {
            hold.setStatus("RELEASED");
            seatHoldRepository.save(hold);

            Seat seat = hold.getSeat();
            if (seat != null && "HELD".equalsIgnoreCase(seat.getStatus())) {
                seat.setStatus("AVAILABLE");
                seatRepository.save(seat);
            }
        }
    }

    private Trip findTripByTripIdOrId(String tripIdInput) {
        if (tripIdInput == null || tripIdInput.isBlank()) {
            throw new ResourceNotFoundException("Mã chuyến xe không được để trống!");
        }

        var byTripId = tripRepository.findByTripId(tripIdInput);
        if (byTripId.isPresent()) return byTripId.get();

        try {
            Long id = Long.parseLong(tripIdInput);
            var byId = tripRepository.findById(id);
            if (byId.isPresent()) return byId.get();
        } catch (NumberFormatException ignored) {}

        var byCanonical = tripRepository.findByCanonicalTripKey(tripIdInput);
        if (byCanonical.isPresent()) return byCanonical.get();

        throw new ResourceNotFoundException("Không tìm thấy chuyến xe với mã: " + tripIdInput + " trong cơ sở dữ liệu!");
    }
}
