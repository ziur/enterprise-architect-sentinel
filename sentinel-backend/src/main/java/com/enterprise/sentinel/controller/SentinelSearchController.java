package com.enterprise.sentinel.controller;

import com.enterprise.sentinel.domain.SearchRequest;
import com.enterprise.sentinel.domain.SearchResponse;
import com.enterprise.sentinel.service.SentinelSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * REST controller for semantic code search endpoints.
 * Provides both streaming and non-streaming search capabilities.
 */
@Slf4j
@RestController
@RequestMapping("/api/sentinel")
@RequiredArgsConstructor
public class SentinelSearchController {

    private final SentinelSearchService searchService;

    /**
     * Streaming semantic search endpoint.
     * Returns AI-generated responses as server-sent events.
     *
     * GET /api/sentinel/search/stream?query=...&topK=5&threshold=0.7
     *
     * @param query         The search query or question
     * @param topK          Number of similar documents to retrieve (default: 5)
     * @param threshold     Minimum similarity threshold (default: 0.7)
     * @return Flux of response chunks
     */
    @GetMapping(value = "/search/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> searchStreaming(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") Integer topK,
            @RequestParam(defaultValue = "0.7") Double threshold,
            @RequestParam(defaultValue = "true") Boolean includeContext
    ) {
        log.info("Streaming search request: query='{}', topK={}, threshold={}", query, topK, threshold);

        SearchRequest request = new SearchRequest(query, topK, threshold, includeContext);
        return searchService.searchStreaming(request);
    }

    /**
     * Non-streaming semantic search endpoint.
     * Returns complete response with answer and matching code chunks.
     *
     * POST /api/sentinel/search
     *
     * @param request Search request payload
     * @return SearchResponse with answer and matches
     */
    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request) {
        log.info("Search request: {}", request);
        return searchService.search(request);
    }

    /**
     * Simple GET endpoint for quick queries.
     *
     * GET /api/sentinel/search?query=...
     *
     * @param query The search query
     * @return SearchResponse with answer and matches
     */
    @GetMapping("/search")
    public SearchResponse searchGet(@RequestParam String query) {
        log.info("GET search request: query='{}'", query);
        SearchRequest request = new SearchRequest(query);
        return searchService.search(request);
    }
}
