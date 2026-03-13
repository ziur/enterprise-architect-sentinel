package com.enterprise.sentinel.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;

/**
 * Orchestrates the RAG ingestion pipeline for a target codebase.
 *
 * <p>Pipeline stages:
 * <ol>
 *   <li>Load documents from the file system (source files, docs, configs).</li>
 *   <li>Split documents into overlapping chunks suitable for embedding.</li>
 *   <li>Embed each chunk via the configured {@link EmbeddingModel}.</li>
 *   <li>Persist vectors + metadata to the {@link EmbeddingStore} (PGVector).</li>
 * </ol>
 *
 * <p>LangChain4j beans ({@code EmbeddingModel}, {@code EmbeddingStore}) are
 * auto-configured from {@code application.yml} via the Spring Boot starters.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    /**
     * Asynchronously ingest all supported documents under {@code sourcePath}.
     *
     * @param sourcePath absolute path to the directory to ingest.
     */
    @Async
    public void ingest(String sourcePath) {
        log.info("Starting ingestion from path: {}", sourcePath);

        // --- Stage 1: Load -----------------------------------------------
        List<Document> documents = FileSystemDocumentLoader
                .loadDocumentsRecursively(Path.of(sourcePath));

        log.info("Loaded {} document(s) from {}", documents.size(), sourcePath);

        // --- Stage 2-4: Split → Embed → Store (via convenience builder) ---
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(
                        // 1 000 tokens per chunk, 200-token overlap keeps context at boundaries
                        DocumentSplitters.recursive(1_000, 200))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        ingestor.ingest(documents);

        log.info("Ingestion complete for path: {}", sourcePath);
    }

    /**
     * Placeholder: remove all vectors associated with a given source path.
     * Implement once PGVector metadata-filtering API is wired up.
     *
     * @param sourcePath path whose embeddings should be purged.
     */
    public void purge(String sourcePath) {
        // TODO: embeddingStore.removeAll(filter) — requires metadata-based filtering
        log.warn("purge() not yet implemented for path: {}", sourcePath);
    }
}
