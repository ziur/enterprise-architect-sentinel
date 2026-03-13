package com.enterprise.sentinel.domain;

import java.time.Instant;
import java.util.Map;

/**
 * Represents a chunk of code extracted from the target codebase.
 * Immutable record for storing code content with metadata.
 *
 * @param id           Unique identifier for this chunk
 * @param content      The actual code content
 * @param filePath     Relative path to the source file
 * @param moduleName   Maven/Gradle module name
 * @param language     Programming language (java, typescript, xml, etc.)
 * @param fileHash     SHA-256 hash of the source file for change detection
 * @param lastModified Timestamp when the source file was last modified
 * @param metadata     Additional metadata (line numbers, class names, etc.)
 */
public record CodeChunk(
        String id,
        String content,
        String filePath,
        String moduleName,
        String language,
        String fileHash,
        Instant lastModified,
        Map<String, Object> metadata
) {
    /**
     * Creates a CodeChunk with minimal required fields.
     */
    public CodeChunk(String content, String filePath, String language) {
        this(
                null,
                content,
                filePath,
                extractModuleName(filePath),
                language,
                null,
                Instant.now(),
                Map.of()
        );
    }

    /**
     * Extracts module name from file path.
     * Example: "customers-service/src/main/java/..." -> "customers-service"
     */
    private static String extractModuleName(String filePath) {
        if (filePath == null) return "unknown";
        int slashIndex = filePath.indexOf('/');
        if (slashIndex > 0) {
            return filePath.substring(0, slashIndex);
        }
        return "root";
    }

    /**
     * Creates a copy with updated metadata.
     */
    public CodeChunk withMetadata(Map<String, Object> newMetadata) {
        return new CodeChunk(
                id,
                content,
                filePath,
                moduleName,
                language,
                fileHash,
                lastModified,
                newMetadata
        );
    }

    /**
     * Creates a copy with file hash.
     */
    public CodeChunk withFileHash(String hash) {
        return new CodeChunk(
                id,
                content,
                filePath,
                moduleName,
                language,
                hash,
                lastModified,
                metadata
        );
    }
}
