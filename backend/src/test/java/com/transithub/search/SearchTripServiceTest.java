package com.transithub.search;

import com.transithub.location.entity.Location;
import com.transithub.location.entity.LocationAlias;
import com.transithub.location.repository.LocationAliasRepository;
import com.transithub.location.repository.LocationRepository;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.route.entity.Route;
import com.transithub.route.repository.RouteRepository;
import com.transithub.search.dto.SearchTripRequestDto;
import com.transithub.search.dto.SearchTripResponseDto;
import com.transithub.search.service.SearchTripService;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class SearchTripServiceTest {

    @Autowired
    private SearchTripService searchTripService;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationAliasRepository aliasRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private TransportOperatorRepository operatorRepository;

    @Autowired
    private VehicleTypeRepository vehicleTypeRepository;

    @Autowired
    private TripRepository tripRepository;

    @BeforeEach
    void setUp() {
        Location sgn = locationRepository.save(Location.builder().code("SGN").name("TP. Hồ Chí Minh").province("Hồ Chí Minh").country("Vietnam").build());
        Location dlt = locationRepository.save(Location.builder().code("DLT").name("Đà Lạt").province("Lâm Đồng").country("Vietnam").build());

        aliasRepository.save(LocationAlias.builder().location(sgn).alias("Sài Gòn").normalizedAlias("sai gon").build());
        aliasRepository.save(LocationAlias.builder().location(dlt).alias("Đà Lạt").normalizedAlias("da lat").build());

        TransportOperator futa = operatorRepository.save(TransportOperator.builder().operatorCode("FUTA").name("Phương Trang").rating(new BigDecimal("4.70")).build());
        VehicleType limo = vehicleTypeRepository.save(VehicleType.builder().code("LIMOUSINE").name("Xe Limousine VIP").defaultSeats(22).category("BUS").build());

        Route route = routeRepository.save(Route.builder().originLocation(sgn).destinationLocation(dlt).distanceKm(new BigDecimal("300")).estimatedDurationMinutes(360).build());

        OffsetDateTime depTime = LocalDate.now().atTime(8, 0).atOffset(ZoneOffset.ofHours(7));
        OffsetDateTime arrTime = depTime.plusHours(6);

        Trip trip = new Trip();
        trip.setTripId("TRIP-SEARCH-TEST-1");
        trip.setRoute(route);
        trip.setOperator(futa);
        trip.setVehicleType(limo);
        trip.setDepartureTime(depTime);
        trip.setArrivalTime(arrTime);
        trip.setBasePrice(new BigDecimal("300000"));
        trip.setTotalSeats(22);
        trip.setStatus("SCHEDULED");
        tripRepository.save(trip);
    }

    @Test
    void searchTrips_withAliasQuery_shouldReturnMatchingTrips() {
        SearchTripRequestDto request = new SearchTripRequestDto(
                "Sài Gòn", "Đà Lạt", LocalDate.now(), null, null, null, null, null, "RECOMMENDED", 0, 10
        );

        SearchTripResponseDto response = searchTripService.searchTrips(request);

        assertThat(response).isNotNull();
        assertThat(response.totalElements()).isGreaterThanOrEqualTo(1);
        assertThat(response.content().get(0).originLocationCode()).isEqualTo("SGN");
        assertThat(response.content().get(0).destinationLocationCode()).isEqualTo("DLT");
    }
}
