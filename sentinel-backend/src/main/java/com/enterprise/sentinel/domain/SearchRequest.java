package com.enterprise.sentinel.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for semantic code search.
 *
 * @param query          The search query or question
 * @param topK           Number of similar documents to retrieve (default: 5)
 * @param threshold      Minimum similarity threshold (0.0 - 1.0, default: 0.7)
 * @param includeContext Whether to include surrounding context in results
 */
public record SearchRequest(
        @NotBlank(message = "Query cannot be blank")
        String query,

        @Min(value = 1, message = "topK must be at least 1")
        @Max(value = 50, message = "topK cannot exceed 50")
        Integer topK,

        @Min(value = 0, message = "Threshold must be between 0 and 1")
        @Max(value = 1, message = "Threshold must be between 0 and 1")
        Double threshold,

        Boolean includeContext
) {
    /**
     * Creates a SearchRequest with default values.
     */
    public SearchRequest(String query) {
        this(query, 5, 0.7, true);
    }

    /**
     * Applies default values if null.
     */
    public SearchRequest {
        topK = topK != null ? topK : 5;
        threshold = threshold != null ? threshold : 0.7;
        includeContext = includeContext != null ? includeContext : true;
    }
}
