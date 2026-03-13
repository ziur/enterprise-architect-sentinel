package com.enterprise.sentinel.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Result of a codebase ingestion operation.
 * Immutable record capturing ingestion statistics.
 *
 * @param totalFiles      Total number of files processed
 * @param totalChunks     Total number of chunks created
 * @param skippedFiles    Number of files skipped (unchanged)
 * @param failedFiles     Number of files that failed to process
 * @param startTime       When ingestion started
 * @param endTime         When ingestion completed
 * @param duration        Total duration of ingestion
 * @param targetPath      Path to the target codebase
 */
public record IngestionResult(
        int totalFiles,
        int totalChunks,
        int skippedFiles,
        int failedFiles,
        Instant startTime,
        Instant endTime,
        Duration duration,
        String targetPath
) {
    /**
     * Creates a builder for IngestionResult.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for IngestionResult.
     */
    public static class Builder {
        private int totalFiles;
        private int totalChunks;
        private int skippedFiles;
        private int failedFiles;
        private Instant startTime;
        private Instant endTime;
        private String targetPath;

        public Builder totalFiles(int totalFiles) {
            this.totalFiles = totalFiles;
            return this;
        }

        public Builder totalChunks(int totalChunks) {
            this.totalChunks = totalChunks;
            return this;
        }

        public Builder skippedFiles(int skippedFiles) {
            this.skippedFiles = skippedFiles;
            return this;
        }

        public Builder failedFiles(int failedFiles) {
            this.failedFiles = failedFiles;
            return this;
        }

        public Builder startTime(Instant startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder endTime(Instant endTime) {
            this.endTime = endTime;
            return this;
        }

        public Builder targetPath(String targetPath) {
            this.targetPath = targetPath;
            return this;
        }

        public IngestionResult build() {
            Duration duration = Duration.between(startTime, endTime);
            return new IngestionResult(
                    totalFiles,
                    totalChunks,
                    skippedFiles,
                    failedFiles,
                    startTime,
                    endTime,
                    duration,
                    targetPath
            );
        }
    }
}
