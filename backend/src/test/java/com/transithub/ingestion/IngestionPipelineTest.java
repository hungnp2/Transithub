package com.transithub.ingestion;

import com.transithub.ingestion.entity.DataSource;
import com.transithub.ingestion.entity.ExternalTrip;
import com.transithub.ingestion.repository.DataSourceRepository;
import com.transithub.ingestion.service.IngestionService;
import com.transithub.location.entity.Location;
import com.transithub.location.entity.LocationAlias;
import com.transithub.location.repository.LocationAliasRepository;
import com.transithub.location.repository.LocationRepository;
import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import com.transithub.trip.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class IngestionPipelineTest {

    @LocalServerPort
    private int port;

    @Autowired
    private IngestionService ingestionService;

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationAliasRepository aliasRepository;

    @Autowired
    private TransportOperatorRepository operatorRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private com.transithub.trip.repository.VehicleTypeRepository vehicleTypeRepository;

    @BeforeEach
    void setUp() {
        // Seed Vehicle Types
        vehicleTypeRepository.save(com.transithub.trip.entity.VehicleType.builder().code("SLEEPER").name("Xe Giường Nằm").defaultSeats(40).category("BUS").build());
        vehicleTypeRepository.save(com.transithub.trip.entity.VehicleType.builder().code("LIMOUSINE").name("Xe Limousine VIP").defaultSeats(22).category("BUS").build());
        vehicleTypeRepository.save(com.transithub.trip.entity.VehicleType.builder().code("SEATER").name("Xe Ghế Ngồi VIP").defaultSeats(29).category("BUS").build());
        vehicleTypeRepository.save(com.transithub.trip.entity.VehicleType.builder().code("CABIN").name("Xe Cabin Đôi").defaultSeats(24).category("BUS").build());
        // 1. Seed Locations
        Location sgn = locationRepository.save(Location.builder()
                .code("SGN").name("TP. Hồ Chí Minh").province("Hồ Chí Minh").country("Vietnam").build());
        Location dlt = locationRepository.save(Location.builder()
                .code("DLT").name("Đà Lạt").province("Lâm Đồng").country("Vietnam").build());
        Location han = locationRepository.save(Location.builder()
                .code("HAN").name("Hà Nội").province("Hà Nội").country("Vietnam").build());
        Location spa = locationRepository.save(Location.builder()
                .code("SPA").name("Sapa").province("Lào Cai").country("Vietnam").build());
        Location dad = locationRepository.save(Location.builder()
                .code("DAD").name("Đà Nẵng").province("Đà Nẵng").country("Vietnam").build());
        Location hue = locationRepository.save(Location.builder()
                .code("HUE").name("Huế").province("Thừa Thiên Huế").country("Vietnam").build());
        Location vtu = locationRepository.save(Location.builder()
                .code("VTU").name("Vũng Tàu").province("Bà Rịa - Vũng Tàu").country("Vietnam").build());
        Location hlg = locationRepository.save(Location.builder()
                .code("HLG").name("Hạ Long").province("Quảng Ninh").country("Vietnam").build());

        // Seed Aliases
        aliasRepository.save(LocationAlias.builder().location(sgn).alias("Sài Gòn").normalizedAlias("sai gon").build());
        aliasRepository.save(LocationAlias.builder().location(sgn).alias("TPHCM").normalizedAlias("tphcm").build());
        aliasRepository.save(LocationAlias.builder().location(sgn).alias("HCMC").normalizedAlias("hcmc").build());
        aliasRepository.save(LocationAlias.builder().location(dlt).alias("Đà Lạt").normalizedAlias("da lat").build());
        aliasRepository.save(LocationAlias.builder().location(spa).alias("Sapa").normalizedAlias("sapa").build());
        aliasRepository.save(LocationAlias.builder().location(hlg).alias("Bãi Cháy").normalizedAlias("bai chay").build());

        // 2. Seed Operators
        operatorRepository.save(TransportOperator.builder().operatorCode("FUTA").name("Phương Trang").rating(new BigDecimal("4.70")).build());
        operatorRepository.save(TransportOperator.builder().operatorCode("THANH_BUOI").name("Thành Bưởi").rating(new BigDecimal("4.50")).build());
        operatorRepository.save(TransportOperator.builder().operatorCode("HOANG_LONG").name("Hoàng Long").rating(new BigDecimal("4.30")).build());
        operatorRepository.save(TransportOperator.builder().operatorCode("KUMHO_SAMCO").name("Kumho Samco").rating(new BigDecimal("4.60")).build());

        // 3. Seed DataSources
        dataSourceRepository.save(DataSource.builder()
                .code("PROVIDER_A")
                .name("Provider A JSON")
                .sourceType("JSON_API")
                .baseUrl("http://localhost:" + port + "/api/v1/mock/provider-a/trips")
                .status("ACTIVE")
                .build());

        dataSourceRepository.save(DataSource.builder()
                .code("PROVIDER_B")
                .name("Provider B HTML")
                .sourceType("HTML_SCRAPER")
                .baseUrl("http://localhost:" + port + "/api/v1/mock/provider-b/trips-page")
                .status("ACTIVE")
                .build());
    }

    @Test
    void testIngestAllActiveSources_shouldNormalizeAndDeduplicateTrips() {
        // Trigger Ingestion for all active mock sources
        List<ExternalTrip> externalTrips = ingestionService.ingestAllActiveSources();

        assertThat(externalTrips).isNotEmpty();
        assertThat(externalTrips.size()).isGreaterThanOrEqualTo(4);

        // Verify canonical merged trips created in DB
        var canonicalTrips = tripRepository.findAll();
        assertThat(canonicalTrips).isNotEmpty();

        // Verify canonical trip fields normalized properly
        boolean containsSgnDlt = canonicalTrips.stream()
                .anyMatch(t -> t.getRoute().getOriginLocation().getCode().equals("SGN")
                        && t.getRoute().getDestinationLocation().getCode().equals("DLT"));
        assertThat(containsSgnDlt).isTrue();
    }
}
