package com.transithub.booking.service;

import com.transithub.booking.dto.BookingResponseDto;
import com.transithub.booking.dto.CreateBookingRequestDto;
import com.transithub.booking.entity.Booking;
import com.transithub.booking.entity.BookingSeat;
import com.transithub.booking.entity.BookingSeatId;
import com.transithub.booking.repository.BookingRepository;
import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.location.entity.Location;
import com.transithub.location.repository.LocationRepository;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.route.entity.Route;
import com.transithub.route.repository.RouteRepository;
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
import java.util.Random;

@Service
@Transactional
public class BookingService {

    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final SeatHoldRepository seatHoldRepository;
    private final BookingRepository bookingRepository;
    private final RouteRepository routeRepository;
    private final LocationRepository locationRepository;
    private final TransportOperatorRepository operatorRepository;
    private final VehicleTypeRepository vehicleTypeRepository;

    public BookingService(TripRepository tripRepository,
                          SeatRepository seatRepository,
                          SeatHoldRepository seatHoldRepository,
                          BookingRepository bookingRepository,
                          RouteRepository routeRepository,
                          LocationRepository locationRepository,
                          TransportOperatorRepository operatorRepository,
                          VehicleTypeRepository vehicleTypeRepository) {
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.seatHoldRepository = seatHoldRepository;
        this.bookingRepository = bookingRepository;
        this.routeRepository = routeRepository;
        this.locationRepository = locationRepository;
        this.operatorRepository = operatorRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
    }

    public BookingResponseDto createBooking(CreateBookingRequestDto request) {
        Trip trip = findTripByTripIdOrId(request.tripId());

        // 1. Verify Hold Token
        List<SeatHold> holds = seatHoldRepository.findBySessionIdAndStatus(request.holdToken(), "HELD");
        if (holds.isEmpty()) {
            throw new IllegalStateException("Mã giữ chỗ (holdToken) không hợp lệ hoặc đã hết hạn!");
        }

        // Verify expiration
        OffsetDateTime now = OffsetDateTime.now();
        if (holds.stream().anyMatch(h -> h.getExpiresAt().isBefore(now))) {
            throw new IllegalStateException("Thời gian giữ chỗ (10 phút) đã hết hạn! Vui lòng chọn ghế lại.");
        }

        // 2. Generate Booking Code e.g. THB-20260819-9821
        String datePrefix = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomSuffix = String.format("%04d", new Random().nextInt(10000));
        String bookingCode = "THB-" + datePrefix + "-" + randomSuffix;

        BigDecimal seatPrice = trip.getBasePrice() != null ? trip.getBasePrice() : new BigDecimal("300000");
        BigDecimal totalAmount = BigDecimal.ZERO;

        List<String> bookedSeatCodes = new ArrayList<>();

        // Create Booking Entity
        Booking booking = Booking.builder()
                .trip(trip)
                .bookingCode(bookingCode)
                .customerName(request.passengerName())
                .customerPhone(request.passengerPhone())
                .customerEmail(request.passengerEmail())
                .totalAmount(BigDecimal.ZERO)
                .status("CONFIRMED")
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // 3. Confirm Seats & Create BookingSeat Links
        for (SeatHold hold : holds) {
            Seat seat = hold.getSeat();

            // Update Seat status
            seat.setStatus("BOOKED");
            seatRepository.save(seat);

            // Confirm Hold
            hold.setStatus("CONFIRMED");
            seatHoldRepository.save(hold);

            // BookingSeat Link
            BookingSeat bookingSeat = BookingSeat.builder()
                    .id(new BookingSeatId(savedBooking.getId(), seat.getId()))
                    .booking(savedBooking)
                    .seat(seat)
                    .build();

            savedBooking.getBookingSeats().add(bookingSeat);
            bookedSeatCodes.add(seat.getSeatCode());
            totalAmount = totalAmount.add(seatPrice);
        }

        savedBooking.setTotalAmount(totalAmount);
        Booking finalBooking = bookingRepository.save(savedBooking);

        return new BookingResponseDto(
                finalBooking.getId(),
                finalBooking.getBookingCode(),
                trip.getTripId(),
                trip.getOperator() != null ? trip.getOperator().getName() : "Phương Trang",
                finalBooking.getCustomerName(),
                finalBooking.getCustomerPhone(),
                finalBooking.getCustomerEmail(),
                bookedSeatCodes,
                finalBooking.getTotalAmount(),
                finalBooking.getStatus(),
                finalBooking.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public BookingResponseDto getBookingByCode(String bookingCode) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + bookingCode));

        List<String> seats = booking.getBookingSeats().stream()
                .map(bs -> bs.getSeat() != null ? bs.getSeat().getSeatCode() : "N/A")
                .toList();

        return new BookingResponseDto(
                booking.getId(),
                booking.getBookingCode(),
                booking.getTrip().getTripId(),
                booking.getTrip().getOperator() != null ? booking.getTrip().getOperator().getName() : "N/A",
                booking.getCustomerName(),
                booking.getCustomerPhone(),
                booking.getCustomerEmail(),
                seats,
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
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
