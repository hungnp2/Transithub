package com.transithub.seat.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.seat.dto.SeatHoldRequestDto;
import com.transithub.seat.dto.SeatHoldResponseDto;
import com.transithub.seat.dto.SeatResponseDto;
import com.transithub.seat.entity.Seat;
import com.transithub.seat.entity.SeatHold;
import com.transithub.seat.repository.SeatHoldRepository;
import com.transithub.seat.repository.SeatRepository;
import com.transithub.trip.entity.Trip;
import com.transithub.trip.repository.TripRepository;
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

    public SeatService(TripRepository tripRepository,
                       SeatRepository seatRepository,
                       SeatHoldRepository seatHoldRepository) {
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.seatHoldRepository = seatHoldRepository;
    }

    public List<SeatResponseDto> getSeatMap(String tripId) {
        Trip trip = findTripByTripIdOrId(tripId);

        // Auto release expired holds first
        releaseExpiredHolds();

        List<Seat> seats = seatRepository.findByTrip(trip);
        return seats.stream().map(s -> new SeatResponseDto(
                s.getId(),
                s.getSeatCode(),
                s.getStatus(),
                s.getVersion()
        )).toList();
    }

    public SeatHoldResponseDto holdSeats(SeatHoldRequestDto request) {
        Trip trip = findTripByTripIdOrId(request.tripId());

        // 1. Cleanup any expired holds before holding new seats
        releaseExpiredHolds();

        // 2. Validate & Hold Seats (Optimistic Locking via @Version on Seat)
        List<String> heldCodes = new ArrayList<>();
        BigDecimal seatPrice = trip.getBasePrice() != null ? trip.getBasePrice() : new BigDecimal("300000");
        BigDecimal totalAmount = BigDecimal.ZERO;

        String session = (request.sessionId() != null && !request.sessionId().isBlank())
                ? request.sessionId() : "SESS-" + System.currentTimeMillis();

        String holdToken = "HOLD-" + session + "-" + System.currentTimeMillis();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(10);

        for (String seatCode : request.seatCodes()) {
            Seat seat = seatRepository.findByTripAndSeatCode(trip, seatCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghế " + seatCode + " trên chuyến " + request.tripId()));

            if (!"AVAILABLE".equalsIgnoreCase(seat.getStatus())) {
                throw new IllegalStateException("Ghế " + seatCode + " hiện đã có người giữ hoặc đặt!");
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

            heldCodes.add(seatCode);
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
        var byTripId = tripRepository.findByTripId(tripIdInput);
        if (byTripId.isPresent()) return byTripId.get();

        try {
            Long id = Long.parseLong(tripIdInput);
            return tripRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chuyến xe với ID: " + tripIdInput));
        } catch (NumberFormatException e) {
            throw new ResourceNotFoundException("Không tìm thấy chuyến xe với tripId: " + tripIdInput);
        }
    }
}
