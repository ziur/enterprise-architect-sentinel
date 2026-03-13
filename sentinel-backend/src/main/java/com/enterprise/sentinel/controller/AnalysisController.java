package com.enterprise.sentinel.controller;

import com.enterprise.sentinel.service.IngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST facade for triggering and querying architectural analysis.
 *
 * <p>All endpoints are under {@code /api/v1/analysis}. Authentication
 * is enforced by the SecurityFilterChain defined in SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final IngestionService ingestionService;

    /**
     * Health-check / smoke-test endpoint.
     * GET /api/v1/analysis/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "module", "sentinel-backend"));
    }

    /**
     * Trigger ingestion of the target codebase.
     * POST /api/v1/analysis/ingest
     *
     * @param sourcePath absolute path on the server to ingest (passed as JSON body).
     *                   Example: {@code { "sourcePath": "/workspace/target-codebase" }}
     */
    @PostMapping("/ingest")
    public ResponseEntity<Map<String, String>> ingest(
            @RequestBody Map<String, String> body) {

        String sourcePath = body.get("sourcePath");
        // TODO: validate sourcePath against an allowlist before use
        ingestionService.ingest(sourcePath);

        return ResponseEntity.accepted()
                .body(Map.of("message", "Ingestion started", "sourcePath", sourcePath));
    }

    /**
     * Submit a natural-language question about the ingested codebase.
     * POST /api/v1/analysis/query
     *
     * @param body JSON with {@code "question"} key.
     */
    @PostMapping("/query")
    public ResponseEntity<Map<String, String>> query(
            @RequestBody Map<String, String> body) {

        String question = body.get("question");
        // TODO: delegate to an AiService / RAG chain injected via LangChain4j
        String answer = "Placeholder answer for: " + question;

        return ResponseEntity.ok(Map.of("question", question, "answer", answer));
    }
}
