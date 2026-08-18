package com.transithub.ingestion.mock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mock/provider-a")
@Tag(name = "5. API Giả Lập Nguồn - Provider A (JSON API)", description = "Endpoint giả lập JSON REST API của nhà xe đối tác A")
public class MockProviderAController {

    private static final Logger log = LoggerFactory.getLogger(MockProviderAController.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/trips")
    @Operation(summary = "Lấy dữ liệu chuyến xe thô định dạng JSON", description = "Trả về mảng JSON giả lập chứa danh sách các chuyến xe đối tác A")
    public ResponseEntity<List<ProviderATripDto>> getTrips() {
        // 1. Try reading from crawldata/big_trips_dataset.json if available
        File datasetFile = new File("../crawldata/big_trips_dataset.json");
        if (datasetFile.exists()) {
            try {
                List<ProviderATripDto> dataset = objectMapper.readValue(datasetFile, new TypeReference<List<ProviderATripDto>>() {});
                log.info("Serving {} trips from crawldata/big_trips_dataset.json", dataset.size());
                return ResponseEntity.ok(dataset);
            } catch (Exception e) {
                log.warn("Could not read big_trips_dataset.json, falling back to dynamic generator: {}", e.getMessage());
            }
        }

        // 2. Fallback dynamic generator (100+ trips)
        List<ProviderATripDto> generated = generateFallbackTrips();
        return ResponseEntity.ok(generated);
    }

    private List<ProviderATripDto> generateFallbackTrips() {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withHour(6).withMinute(0).withSecond(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<ProviderATripDto> trips = new ArrayList<>();
        String[] operators = {"FUTA", "THANH_BUOI", "HOANG_LONG", "KUMHO_SAMCO"};
        String[][] routes = {
                {"Sài Gòn", "Đà Lạt", "290000.00", "Giường nằm 34 chỗ"},
                {"TPHCM", "Đà Lạt", "310000.00", "Limousine 22 phòng"},
                {"Hà Nội", "Sapa", "350000.00", "Cabin đôi VIP"},
                {"Hà Nội", "Hạ Long", "220000.00", "Limousine 11 chỗ"},
                {"Sài Gòn", "Vũng Tàu", "190000.00", "Limousine 9 chỗ"},
                {"Đà Nẵng", "Huế", "150000.00", "Ghế ngồi VIP"}
        };

        int id = 100;
        for (int day = 0; day < 5; day++) {
            LocalDateTime depDay = tomorrow.plusDays(day);
            for (String[] route : routes) {
                for (String op : operators) {
                    id++;
                    trips.add(new ProviderATripDto(
                            "PA-GEN-" + id,
                            op,
                            route[0],
                            route[1],
                            depDay.format(formatter),
                            depDay.plusHours(6).format(formatter),
                            new BigDecimal(route[2]),
                            route[3],
                            34
                    ));
                }
            }
        }
        return trips;
    }
}
