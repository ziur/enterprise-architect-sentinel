package com.enterprise.sentinel.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuration properties for codebase ingestion.
 * Binds to sentinel.ingestion.* in application.yml.
 */
@ConfigurationProperties(prefix = "sentinel.ingestion")
public record IngestionProperties(
        int chunkSize,
        int chunkOverlap,
        String targetPath,
        String fileExtensions,
        String excludePatterns
) {
    /**
     * Returns allowed file extensions as a list.
     */
    public List<String> getFileExtensionsList() {
        return List.of(fileExtensions.split(","));
    }

    /**
     * Returns exclude patterns as a list.
     */
    public List<String> getExcludePatternsList() {
        return List.of(excludePatterns.split(","));
    }
}
