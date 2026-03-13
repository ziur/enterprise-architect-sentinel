package com.enterprise.sentinel.domain;

import java.util.List;

/**
 * Response payload for semantic code search.
 *
 * @param answer      The AI-generated answer to the query
 * @param matches     List of matching code chunks
 * @param query       The original query
 * @param tokensUsed  Number of tokens consumed by the LLM
 */
public record SearchResponse(
        String answer,
        List<CodeMatch> matches,
        String query,
        Integer tokensUsed
) {
    /**
     * Represents a single matching code chunk.
     */
    public record CodeMatch(
            String content,
            String filePath,
            String moduleName,
            String language,
            double score
    ) {
    }
}
