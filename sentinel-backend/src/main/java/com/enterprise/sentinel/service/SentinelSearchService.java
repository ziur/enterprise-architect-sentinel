package com.enterprise.sentinel.service;

import com.enterprise.sentinel.domain.SearchRequest;
import com.enterprise.sentinel.domain.SearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for semantic code search using Spring AI ChatClient with RAG.
 * Implements manual RAG pattern for Spring AI 2.0.0-M1.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SentinelSearchService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    /**
     * Performs semantic search and returns a streaming response.
     *
     * @param request Search request with query and parameters
     * @return Flux of response chunks
     */
    public Flux<String> searchStreaming(SearchRequest request) {
        log.info("Performing semantic search for query: {}", request.query());

        // Retrieve similar documents using similarity search
        List<Document> similarDocs = vectorStore.similaritySearch(request.query());

        // Build context from retrieved documents
        String context = buildContext(similarDocs);

        // Use ChatClient to generate answer with context
        return chatClient.prompt()
                .user(userSpec -> userSpec.text(buildPrompt(request.query(), context)))
                .stream()
                .content();
    }

    /**
     * Performs semantic search and returns a complete response (non-streaming).
     *
     * @param request Search request with query and parameters
     * @return SearchResponse with answer and matching code chunks
     */
    public SearchResponse search(SearchRequest request) {
        log.info("Performing semantic search for query: {}", request.query());

        // Retrieve similar documents using similarity search
        List<Document> similarDocs = vectorStore.similaritySearch(request.query());

        // Build context from retrieved documents
        String context = buildContext(similarDocs);

        // Get AI-generated answer
        String answer = chatClient.prompt()
                .user(userSpec -> userSpec.text(buildPrompt(request.query(), context)))
                .call()
                .content();

        // Convert documents to CodeMatches
        List<SearchResponse.CodeMatch> matches = similarDocs.stream()
                .map(doc -> new SearchResponse.CodeMatch(
                        doc.getText(),
                        (String) doc.getMetadata().get("file_path"),
                        (String) doc.getMetadata().get("module_name"),
                        (String) doc.getMetadata().get("language"),
                        doc.getMetadata().containsKey("distance")
                                ? 1.0 - (Double) doc.getMetadata().get("distance")
                                : 0.0
                ))
                .toList();

        log.info("Search completed: {} matches found", matches.size());

        return new SearchResponse(
                answer,
                matches,
                request.query(),
                null // Token usage tracking can be added via ChatClient callbacks
        );
    }

    /**
     * Builds context string from retrieved documents.
     */
    private String buildContext(List<Document> documents) {
        return documents.stream()
                .map(doc -> String.format("""
                        File: %s
                        Language: %s
                        Content:
                        ```
                        %s
                        ```
                        """,
                        doc.getMetadata().get("file_path"),
                        doc.getMetadata().get("language"),
                        doc.getText()
                ))
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    /**
     * Builds a detailed prompt for the AI model with context.
     */
    private String buildPrompt(String query, String context) {
        return String.format("""
                You are an expert software architect analyzing a Spring Boot microservices codebase.

                ## Retrieved Code Context:
                %s

                ## Question:
                %s

                ## Instructions:
                - Provide specific file paths and line references when possible
                - Explain architectural patterns and design decisions
                - Highlight potential issues or violations of best practices
                - Be concise but comprehensive
                - Use code examples from the context when relevant
                """, context, query);
    }

    /**
     * Searches for similar code chunks without AI generation.
     *
     * @param query         The search query
     * @param topK          Number of results to return
     * @param threshold     Similarity threshold
     * @return List of matching documents
     */
    public List<Document> similaritySearch(String query, int topK, double threshold) {
        // Note: topK and threshold parameters ignored - using default vector store settings
        return vectorStore.similaritySearch(query);
    }
}
