package com.transithub.payment;

import com.transithub.booking.dto.BookingResponseDto;
import com.transithub.booking.dto.CreateBookingRequestDto;
import com.transithub.booking.service.BookingService;
import com.transithub.location.entity.Location;
import com.transithub.location.repository.LocationRepository;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.payment.dto.CreatePaymentRequestDto;
import com.transithub.payment.dto.PaymentResponseDto;
import com.transithub.payment.dto.PaymentWebhookRequestDto;
import com.transithub.payment.dto.PaymentWebhookResponseDto;
import com.transithub.payment.service.PaymentService;
import com.transithub.route.entity.Route;
import com.transithub.route.repository.RouteRepository;
import com.transithub.seat.dto.SeatHoldRequestDto;
import com.transithub.seat.dto.SeatHoldResponseDto;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Transactional
public class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SeatService seatService;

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
    private BookingResponseDto createdBooking;

    @BeforeEach
    void setUp() {
        Location sgn = locationRepository.save(Location.builder().code("SGN_PAY").name("Sài Gòn Pay").province("TPHCM").country("Vietnam").build());
        Location dlt = locationRepository.save(Location.builder().code("DLT_PAY").name("Đà Lạt Pay").province("Lâm Đồng").country("Vietnam").build());

        TransportOperator futa = operatorRepository.save(TransportOperator.builder().operatorCode("FUTA_PAY").name("Phương Trang Pay").rating(new BigDecimal("4.80")).build());
        VehicleType limo = vehicleTypeRepository.save(VehicleType.builder().code("LIMOUSINE_PAY").name("Limousine 22 Chỗ").defaultSeats(22).category("BUS").build());

        Route route = routeRepository.save(Route.builder().originLocation(sgn).destinationLocation(dlt).distanceKm(new BigDecimal("300")).estimatedDurationMinutes(360).build());

        OffsetDateTime depTime = LocalDate.now().plusDays(1).atTime(10, 0).atOffset(ZoneOffset.ofHours(7));

        testTrip = new Trip();
        testTrip.setTripId("TRIP-PAY-TEST-1");
        testTrip.setRoute(route);
        testTrip.setOperator(futa);
        testTrip.setVehicleType(limo);
        testTrip.setDepartureTime(depTime);
        testTrip.setArrivalTime(depTime.plusHours(6));
        testTrip.setBasePrice(new BigDecimal("350000"));
        testTrip.setTotalSeats(10);
        testTrip.setStatus("SCHEDULED");
        testTrip = tripRepository.save(testTrip);

        for (int i = 1; i <= 5; i++) {
            seatRepository.save(Seat.builder()
                    .trip(testTrip)
                    .seatCode("P0" + i)
                    .status("AVAILABLE")
                    .build());
        }

        SeatHoldResponseDto hold = seatService.holdSeats(new SeatHoldRequestDto(
                testTrip.getTripId(), List.of("P01", "P02"), "SESSION-PAY-TEST"
        ));

        createdBooking = bookingService.createBooking(new CreateBookingRequestDto(
                testTrip.getTripId(),
                hold.holdToken(),
                "Trần Hoàng Nam",
                "0987654321",
                "nam.tran@example.com"
        ));
    }

    @Test
    void testInitiatePayment_shouldReturnInitiatedStatus() {
        CreatePaymentRequestDto request = new CreatePaymentRequestDto(
                createdBooking.bookingCode(),
                "VNPAY",
                "http://localhost:5173/confirmation"
        );

        PaymentResponseDto response = paymentService.initiatePayment(request);

        assertThat(response).isNotNull();
        assertThat(response.bookingCode()).isEqualTo(createdBooking.bookingCode());
        assertThat(response.provider()).isEqualTo("VNPAY");
        assertThat(response.status()).isEqualTo("INITIATED");
        assertThat(response.amount()).isEqualByComparingTo("700000");
        assertThat(response.idempotencyKey()).startsWith("PAY-");
    }

    @Test
    void testWebhookProcessing_andIdempotency_shouldSucceed() {
        // 1. Initiate Payment
        PaymentResponseDto initiated = paymentService.initiatePayment(new CreatePaymentRequestDto(
                createdBooking.bookingCode(),
                "MOMO",
                null
        ));

        // 2. Webhook Callback - First Hit
        PaymentWebhookRequestDto webhookRequest = new PaymentWebhookRequestDto(
                "MOMO",
                "MOMO-TXN-888999",
                initiated.idempotencyKey(),
                createdBooking.bookingCode(),
                new BigDecimal("700000"),
                "SUCCESS",
                "checksum123"
        );

        PaymentWebhookResponseDto webhookResponse = paymentService.handleWebhook(webhookRequest);
        assertThat(webhookResponse.success()).isTrue();
        assertThat(webhookResponse.bookingStatus()).isEqualTo("PAID");
        assertThat(webhookResponse.paymentStatus()).isEqualTo("SUCCESS");

        // Verify booking in DB is updated to PAID
        BookingResponseDto updatedBooking = bookingService.getBookingByCode(createdBooking.bookingCode());
        assertThat(updatedBooking.status()).isEqualTo("PAID");

        // 3. Webhook Callback - Second Hit (Idempotent Retry)
        PaymentWebhookResponseDto secondHitResponse = paymentService.handleWebhook(webhookRequest);
        assertThat(secondHitResponse.success()).isTrue();
        assertThat(secondHitResponse.message()).contains("Idempotent response");
        assertThat(secondHitResponse.bookingStatus()).isEqualTo("PAID");
        assertThat(secondHitResponse.paymentStatus()).isEqualTo("SUCCESS");
    }
}
