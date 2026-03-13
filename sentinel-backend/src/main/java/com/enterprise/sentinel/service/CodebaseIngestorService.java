package com.enterprise.sentinel.service;

import com.enterprise.sentinel.config.IngestionProperties;
import com.enterprise.sentinel.domain.CodeChunk;
import com.enterprise.sentinel.domain.IngestionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Service for ingesting codebases into the vector store.
 * Uses Java 21 Virtual Threads for parallelized processing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodebaseIngestorService {

    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;
    private final IngestionProperties properties;

    // Thread-safe counters for statistics
    private final AtomicInteger totalFiles = new AtomicInteger(0);
    private final AtomicInteger totalChunks = new AtomicInteger(0);
    private final AtomicInteger skippedFiles = new AtomicInteger(0);
    private final AtomicInteger failedFiles = new AtomicInteger(0);

    // Cache for file hashes to detect unchanged files
    private final ConcurrentHashMap<String, String> fileHashCache = new ConcurrentHashMap<>();

    /**
     * Ingests the entire codebase from the configured target path.
     *
     * @return IngestionResult with statistics
     */
    public IngestionResult ingestCodebase() throws IOException {
        Instant startTime = Instant.now();
        log.info("Starting codebase ingestion from: {}", properties.targetPath());

        // Reset counters
        totalFiles.set(0);
        totalChunks.set(0);
        skippedFiles.set(0);
        failedFiles.set(0);

        Path targetPath = Paths.get(properties.targetPath());
        if (!Files.exists(targetPath)) {
            throw new IOException("Target path does not exist: " + properties.targetPath());
        }

        // Collect all eligible files
        List<Path> filesToProcess = collectFiles(targetPath);
        log.info("Found {} files to process", filesToProcess.size());

        // Process files in parallel using Virtual Threads
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> futures = filesToProcess.stream()
                    .map(file -> CompletableFuture.runAsync(() -> processFile(file, targetPath), executor))
                    .toList();

            // Wait for all tasks to complete
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }

        Instant endTime = Instant.now();
        IngestionResult result = IngestionResult.builder()
                .totalFiles(totalFiles.get())
                .totalChunks(totalChunks.get())
                .skippedFiles(skippedFiles.get())
                .failedFiles(failedFiles.get())
                .startTime(startTime)
                .endTime(endTime)
                .targetPath(properties.targetPath())
                .build();

        log.info("Ingestion completed: {} files, {} chunks, {} skipped, {} failed in {}",
                result.totalFiles(),
                result.totalChunks(),
                result.skippedFiles(),
                result.failedFiles(),
                result.duration());

        return result;
    }

    /**
     * Collects all files matching the configured extensions and exclusion patterns.
     */
    private List<Path> collectFiles(Path rootPath) throws IOException {
        List<Path> files = new ArrayList<>();
        List<String> extensions = properties.getFileExtensionsList();
        List<String> excludePatterns = properties.getExcludePatternsList();

        Files.walkFileTree(rootPath, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.toString();

                // Check if file should be excluded
                boolean shouldExclude = excludePatterns.stream()
                        .anyMatch(pattern -> fileName.contains(pattern));

                if (!shouldExclude) {
                    // Check if file extension matches
                    boolean matchesExtension = extensions.stream()
                            .anyMatch(ext -> fileName.endsWith(ext));

                    if (matchesExtension) {
                        files.add(file);
                    }
                }

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                String dirName = dir.getFileName().toString();
                // Skip excluded directories
                boolean shouldExclude = excludePatterns.stream()
                        .anyMatch(pattern -> dirName.equals(pattern) || dirName.startsWith("."));

                return shouldExclude ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }
        });

        return files;
    }

    /**
     * Processes a single file: reads content, chunks it, and stores in vector store.
     */
    private void processFile(Path file, Path rootPath) {
        try {
            String relativePath = rootPath.relativize(file).toString().replace("\\", "/");
            String content = Files.readString(file);

            // Calculate file hash for change detection
            String fileHash = calculateHash(content);
            String cachedHash = fileHashCache.get(relativePath);

            // Skip if file hasn't changed
            if (fileHash.equals(cachedHash)) {
                skippedFiles.incrementAndGet();
                log.debug("Skipping unchanged file: {}", relativePath);
                return;
            }

            // Determine language from file extension
            String language = detectLanguage(file);

            // Create CodeChunk
            CodeChunk codeChunk = new CodeChunk(content, relativePath, language)
                    .withFileHash(fileHash);

            // Split into chunks using TokenTextSplitter
            List<Document> chunks = splitIntoChunks(codeChunk);

            // Store chunks in vector store
            vectorStore.add(chunks);

            // Update cache and counters
            fileHashCache.put(relativePath, fileHash);
            totalFiles.incrementAndGet();
            totalChunks.addAndGet(chunks.size());

            log.debug("Processed file: {} ({} chunks)", relativePath, chunks.size());

        } catch (Exception e) {
            failedFiles.incrementAndGet();
            log.error("Failed to process file: {}", file, e);
        }
    }

    /**
     * Splits a CodeChunk into smaller Document chunks using TokenTextSplitter.
     */
    private List<Document> splitIntoChunks(CodeChunk codeChunk) {
        // Create a Spring AI Document with metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("file_path", codeChunk.filePath());
        metadata.put("module_name", codeChunk.moduleName());
        metadata.put("language", codeChunk.language());
        metadata.put("file_hash", codeChunk.fileHash());
        metadata.put("last_modified", codeChunk.lastModified().toString());

        Document document = new Document(codeChunk.content(), metadata);

        // Split using TokenTextSplitter
        return textSplitter.split(document);
    }

    /**
     * Calculates SHA-256 hash of content for change detection.
     */
    private String calculateHash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.warn("SHA-256 algorithm not available, using content length as hash");
            return String.valueOf(content.length());
        }
    }

    /**
     * Detects programming language from file extension.
     */
    private String detectLanguage(Path file) {
        String fileName = file.getFileName().toString();
        if (fileName.endsWith(".java")) return "java";
        if (fileName.endsWith(".ts")) return "typescript";
        if (fileName.endsWith(".js")) return "javascript";
        if (fileName.endsWith(".xml")) return "xml";
        if (fileName.endsWith(".yml") || fileName.endsWith(".yaml")) return "yaml";
        if (fileName.endsWith(".properties")) return "properties";
        if (fileName.endsWith(".md")) return "markdown";
        return "text";
    }

    /**
     * Clears the file hash cache (useful for forcing full re-ingestion).
     */
    public void clearCache() {
        fileHashCache.clear();
        log.info("File hash cache cleared");
    }

    /**
     * Returns current ingestion statistics.
     */
    public Map<String, Integer> getStatistics() {
        return Map.of(
                "totalFiles", totalFiles.get(),
                "totalChunks", totalChunks.get(),
                "skippedFiles", skippedFiles.get(),
                "failedFiles", failedFiles.get(),
                "cacheSize", fileHashCache.size()
        );
    }
}
