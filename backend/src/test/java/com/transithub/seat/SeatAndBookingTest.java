package com.transithub.seat;

import com.transithub.booking.dto.BookingResponseDto;
import com.transithub.booking.dto.CreateBookingRequestDto;
import com.transithub.booking.service.BookingService;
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
import com.transithub.seat.repository.SeatRepository;
import com.transithub.seat.service.SeatService;
import com.transithub.trip.entity.Trip;
import com.transithub.trip.entity.VehicleType;
import com.transithub.trip.repository.TripRepository;
import com.transithub.trip.repository.VehicleTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class SeatAndBookingTest {

    @Autowired
    private SeatService seatService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private TransportOperatorRepository operatorRepository;

    @Autowired
    private VehicleTypeRepository vehicleTypeRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private SeatRepository seatRepository;

    private Trip testTrip;

    @BeforeEach
    void setUp() {
        Location sgn = locationRepository.save(Location.builder().code("SGN_M4").name("Sài Gòn M4").province("TPHCM").country("Vietnam").build());
        Location dlt = locationRepository.save(Location.builder().code("DLT_M4").name("Đà Lạt M4").province("Lâm Đồng").country("Vietnam").build());

        TransportOperator futa = operatorRepository.save(TransportOperator.builder().operatorCode("FUTA_M4").name("FUTA M4").rating(new BigDecimal("4.70")).build());
        VehicleType limo = vehicleTypeRepository.save(VehicleType.builder().code("LIMOUSINE_M4").name("Limousine M4").defaultSeats(22).category("BUS").build());

        Route route = routeRepository.save(Route.builder().originLocation(sgn).destinationLocation(dlt).distanceKm(new BigDecimal("300")).estimatedDurationMinutes(360).build());

        OffsetDateTime depTime = LocalDate.now().plusDays(1).atTime(9, 0).atOffset(ZoneOffset.ofHours(7));

        testTrip = new Trip();
        testTrip.setTripId("TRIP-M4-TEST-1");
        testTrip.setRoute(route);
        testTrip.setOperator(futa);
        testTrip.setVehicleType(limo);
        testTrip.setDepartureTime(depTime);
        testTrip.setArrivalTime(depTime.plusHours(6));
        testTrip.setBasePrice(new BigDecimal("300000"));
        testTrip.setTotalSeats(10);
        testTrip.setStatus("SCHEDULED");
        testTrip = tripRepository.save(testTrip);

        // Seed 10 Seats for the trip
        for (int i = 1; i <= 10; i++) {
            seatRepository.save(Seat.builder()
                    .trip(testTrip)
                    .seatCode("A" + i)
                    .status("AVAILABLE")
                    .build());
        }
    }

    @Test
    void testSeatHoldAndBookingWorkflow_shouldSucceed() {
        // 1. Get Seat Map
        List<SeatResponseDto> seats = seatService.getSeatMap(testTrip.getTripId());
        assertThat(seats).hasSize(10);
        assertThat(seats.get(0).status()).isEqualTo("AVAILABLE");

        // 2. Hold Seats A1, A2
        SeatHoldRequestDto holdRequest = new SeatHoldRequestDto(
                testTrip.getTripId(), List.of("A1", "A2"), "SESSION-M4-TEST"
        );
        SeatHoldResponseDto holdResponse = seatService.holdSeats(holdRequest);

        assertThat(holdResponse).isNotNull();
        assertThat(holdResponse.holdToken()).startsWith("HOLD-");
        assertThat(holdResponse.heldSeatCodes()).containsExactly("A1", "A2");
        assertThat(holdResponse.totalAmount()).isEqualByComparingTo("600000");

        // 3. Confirm double-holding A1 should throw exception
        assertThatThrownBy(() -> seatService.holdSeats(holdRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("hiện đã có người giữ hoặc đặt");

        // 4. Create Booking from Hold Token
        CreateBookingRequestDto bookingRequest = new CreateBookingRequestDto(
                testTrip.getTripId(),
                holdResponse.holdToken(),
                "Nguyễn Văn B",
                "0909999888",
                "nguyenvanb@gmail.com"
        );

        BookingResponseDto bookingResponse = bookingService.createBooking(bookingRequest);
        assertThat(bookingResponse).isNotNull();
        assertThat(bookingResponse.bookingCode()).startsWith("THB-");
        assertThat(bookingResponse.bookedSeats()).containsExactly("A1", "A2");
        assertThat(bookingResponse.status()).isEqualTo("CONFIRMED");

        // 5. Query Booking by Code
        BookingResponseDto queriedBooking = bookingService.getBookingByCode(bookingResponse.bookingCode());
        assertThat(queriedBooking.customerName()).isEqualTo("Nguyễn Văn B");
    }
}
