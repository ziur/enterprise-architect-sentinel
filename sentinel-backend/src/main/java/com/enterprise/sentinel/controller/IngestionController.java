package com.enterprise.sentinel.controller;

import com.enterprise.sentinel.domain.IngestionResult;
import com.enterprise.sentinel.service.CodebaseIngestorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

/**
 * REST controller for codebase ingestion operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/sentinel/ingestion")
@RequiredArgsConstructor
public class IngestionController {

    private final CodebaseIngestorService ingestorService;

    /**
     * Triggers codebase ingestion.
     *
     * POST /api/sentinel/ingestion/start
     *
     * @return IngestionResult with statistics
     */
    @PostMapping("/start")
    public ResponseEntity<IngestionResult> startIngestion() {
        log.info("Starting codebase ingestion via API");

        try {
            IngestionResult result = ingestorService.ingestCodebase();
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            log.error("Ingestion failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Clears the file hash cache to force full re-ingestion.
     *
     * POST /api/sentinel/ingestion/clear-cache
     */
    @PostMapping("/clear-cache")
    public ResponseEntity<Void> clearCache() {
        log.info("Clearing ingestion cache via API");
        ingestorService.clearCache();
        return ResponseEntity.ok().build();
    }

    /**
     * Returns current ingestion statistics.
     *
     * GET /api/sentinel/ingestion/stats
     *
     * @return Map of statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Integer>> getStatistics() {
        return ResponseEntity.ok(ingestorService.getStatistics());
    }
}
