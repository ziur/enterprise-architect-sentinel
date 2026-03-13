package com.enterprise.sentinel.config;

import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Spring AI Vector Store and document processing.
 */
@Configuration
@EnableConfigurationProperties(IngestionProperties.class)
public class VectorStoreConfig {

    /**
     * Token-based text splitter for code-aware chunking.
     * Uses the configured chunk size and overlap from application.yml.
     */
    @Bean
    public TokenTextSplitter tokenTextSplitter(IngestionProperties properties) {
        return TokenTextSplitter.builder()
                .withChunkSize(properties.chunkSize())
                .withMinChunkSizeChars(properties.chunkOverlap())
                .withMinChunkLengthToEmbed(50)
                .withMaxNumChunks(10000)
                .build();
    }
}
