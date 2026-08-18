package com.transithub.ingestion.controller;

import com.transithub.ingestion.dto.ExternalTripResponse;
import com.transithub.ingestion.entity.ExternalTrip;
import com.transithub.ingestion.service.IngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingestion")
@Tag(name = "4. API Thu Thập Dữ Liệu & Crawl Pipeline", description = "Các API kích hoạt cào dữ liệu từ Nguồn đối tác JSON, HTML Web Scraper và Python Scraper")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/trigger")
    @Operation(summary = "Kích hoạt cào tất cả các Nguồn dữ liệu đang hoạt động", description = "Chạy pipeline cào và chuẩn hóa dữ liệu tự động trên tất cả các Nguồn Active (Provider A JSON, Provider B HTML)")
    public ResponseEntity<List<ExternalTripResponse>> triggerAllSources() {
        List<ExternalTrip> results = ingestionService.ingestAllActiveSources();
        List<ExternalTripResponse> response = results.stream().map(ExternalTripResponse::fromEntity).toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/trigger/{sourceId}")
    @Operation(summary = "Kích hoạt cào theo ID Nguồn dữ liệu chỉ định", description = "Chạy cào dữ liệu cho 1 nguồn theo ID (VD: ID 1 = Provider A JSON API, ID 2 = Provider B HTML Scraper)")
    public ResponseEntity<List<ExternalTripResponse>> triggerSingleSource(
            @Parameter(description = "ID Nguồn dữ liệu (DataSource ID)", example = "1")
            @PathVariable("sourceId") Long sourceId) {
        List<ExternalTrip> results = ingestionService.ingestSource(sourceId);
        List<ExternalTripResponse> response = results.stream().map(ExternalTripResponse::fromEntity).toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/trigger-raw")
    @Operation(summary = "Tiếp nhận dữ liệu cào thực tế trực tiếp từ Python Scrapers", description = "Nhận mảng JSON thô do các Script Python cào trực tiếp từ Web (RedBus, Vexere...) đẩy về để đưa vào bộ Chuẩn hóa & Khử trùng lặp")
    public ResponseEntity<List<ExternalTripResponse>> ingestRawScrapedTrips(
            @RequestBody List<com.transithub.ingestion.dto.IngestionRawPayloadDto> rawPayloads) {
        List<ExternalTrip> results = ingestionService.ingestRawScrapedTrips(rawPayloads);
        List<ExternalTripResponse> response = results.stream().map(ExternalTripResponse::fromEntity).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active-routes")
    @Operation(summary = "Lấy danh sách các Tuyến đường cào dữ liệu động từ CSDL", description = "Trả về danh sách 100+ tuyến đường được cấu hình trong CSDL theo thứ tự ưu tiên (Priority 1 -> 3) để các Scraper service tự động kết nối cào dữ liệu")
    public ResponseEntity<List<com.transithub.ingestion.entity.CrawlerRoute>> getActiveCrawlerRoutes() {
        return ResponseEntity.ok(ingestionService.getActiveCrawlerRoutes());
    }
}
