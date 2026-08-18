package com.transithub.ingestion.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.ingestion.entity.DataSource;
import com.transithub.ingestion.entity.ExternalTrip;
import com.transithub.ingestion.fetcher.DataSourceFetcher;
import com.transithub.ingestion.repository.DataSourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final DataSourceRepository dataSourceRepository;
    private final com.transithub.ingestion.repository.CrawlerRouteRepository crawlerRouteRepository;
    private final List<DataSourceFetcher> fetchers;
    private final TripNormalizer tripNormalizer;
    private final DedupService dedupService;

    public IngestionService(DataSourceRepository dataSourceRepository,
                            com.transithub.ingestion.repository.CrawlerRouteRepository crawlerRouteRepository,
                            List<DataSourceFetcher> fetchers,
                            TripNormalizer tripNormalizer,
                            DedupService dedupService) {
        this.dataSourceRepository = dataSourceRepository;
        this.crawlerRouteRepository = crawlerRouteRepository;
        this.fetchers = fetchers;
        this.tripNormalizer = tripNormalizer;
        this.dedupService = dedupService;
    }

    public List<com.transithub.ingestion.entity.CrawlerRoute> getActiveCrawlerRoutes() {
        return crawlerRouteRepository.findByStatusOrderByPriorityAsc("ACTIVE");
    }

    public List<ExternalTrip> ingestSource(Long dataSourceId) {
        DataSource dataSource = dataSourceRepository.findById(dataSourceId)
                .orElseThrow(() -> new ResourceNotFoundException("DataSource not found with ID: " + dataSourceId));

        return executeIngestionForSource(dataSource);
    }

    public List<ExternalTrip> ingestAllActiveSources() {
        List<DataSource> activeSources = dataSourceRepository.findByStatus("ACTIVE");
        List<ExternalTrip> results = new ArrayList<>();

        for (DataSource source : activeSources) {
            try {
                List<ExternalTrip> ingested = executeIngestionForSource(source);
                results.addAll(ingested);
            } catch (Exception e) {
                log.error("Failed to ingest data source ID {}: {}", source.getId(), e.getMessage(), e);
            }
        }
        return results;
    }

    private List<ExternalTrip> executeIngestionForSource(DataSource dataSource) {
        DataSourceFetcher fetcher = fetchers.stream()
                .filter(f -> f.supports(dataSource.getSourceType()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No fetcher supported for source type: " + dataSource.getSourceType()));

        log.info("Starting ingestion for DataSource: {} ({})", dataSource.getName(), dataSource.getSourceType());

        List<RawTripDto> rawTrips = fetcher.fetchTrips(dataSource);
        List<ExternalTrip> ingestedTrips = new ArrayList<>();

        for (RawTripDto raw : rawTrips) {
            try {
                NormalizedTripResult normalized = tripNormalizer.normalize(raw);
                ExternalTrip processed = dedupService.processIngestion(raw, normalized);
                ingestedTrips.add(processed);
            } catch (Exception e) {
                log.error("Error processing raw trip ID {}: {}", raw.sourceTripId(), e.getMessage(), e);
            }
        }

        log.info("Ingestion completed for DataSource {}: {} trips processed", dataSource.getName(), ingestedTrips.size());
        return ingestedTrips;
    }

    public List<ExternalTrip> ingestRawScrapedTrips(List<com.transithub.ingestion.dto.IngestionRawPayloadDto> rawPayloads) {
        DataSource defaultSource = dataSourceRepository.findByCode("PROVIDER_B")
                .orElseGet(() -> dataSourceRepository.findAll().stream().findFirst().orElse(null));

        List<ExternalTrip> results = new ArrayList<>();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (var rawPayload : rawPayloads) {
            try {
                java.time.LocalDateTime depTime = java.time.LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);
                java.time.LocalDateTime arrTime = depTime.plusHours(6);
                if (rawPayload.departureTimeRaw() != null && !rawPayload.departureTimeRaw().isBlank()) {
                    try {
                        String cleanDep = rawPayload.departureTimeRaw().replace("T", " ");
                        if (cleanDep.length() >= 19) cleanDep = cleanDep.substring(0, 19);
                        depTime = java.time.LocalDateTime.parse(cleanDep, formatter);
                    } catch (Exception ignored) {}
                }
                if (rawPayload.arrivalTimeRaw() != null && !rawPayload.arrivalTimeRaw().isBlank()) {
                    try {
                        String cleanArr = rawPayload.arrivalTimeRaw().replace("T", " ");
                        if (cleanArr.length() >= 19) cleanArr = cleanArr.substring(0, 19);
                        arrTime = java.time.LocalDateTime.parse(cleanArr, formatter);
                    } catch (Exception ignored) {}
                }

                RawTripDto rawDto = new RawTripDto(
                        defaultSource != null ? defaultSource.getCode() : "PROVIDER_B",
                        rawPayload.sourceTripId() != null ? rawPayload.sourceTripId() : "RAW-" + System.currentTimeMillis() + "-" + java.util.UUID.randomUUID().toString().substring(0, 5),
                        rawPayload.operatorName(),
                        rawPayload.originLocationRaw(),
                        rawPayload.destinationLocationRaw(),
                        depTime,
                        arrTime,
                        rawPayload.price() != null ? rawPayload.price() : new java.math.BigDecimal("250000.00"),
                        rawPayload.vehicleTypeRaw(),
                        rawPayload.totalSeats() != null ? rawPayload.totalSeats() : 34,
                        rawPayload.rawHtmlPayload()
                );

                NormalizedTripResult normalized = tripNormalizer.normalize(rawDto);
                ExternalTrip processed = dedupService.processIngestion(rawDto, normalized);
                results.add(processed);
            } catch (Exception e) {
                log.error("Error processing raw scraped trip: {}", e.getMessage(), e);
            }
        }
        return results;
    }
}
