package com.transithub.ingestion.scheduler;

import com.transithub.ingestion.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class IngestionScheduler {

    private static final Logger log = LoggerFactory.getLogger(IngestionScheduler.class);

    private final IngestionService ingestionService;

    public IngestionScheduler(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    // Run ingestion every 30 minutes
    @Scheduled(cron = "0 */30 * * * *")
    public void scheduleIngestion() {
        log.info("Triggering scheduled ingestion for all active data sources...");
        try {
            ingestionService.ingestAllActiveSources();
        } catch (Exception e) {
            log.error("Scheduled ingestion job failed: {}", e.getMessage(), e);
        }
    }
}
