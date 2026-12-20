package com.example.docassist_ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class DocumentSearchService {

    private static final Logger log = LoggerFactory.getLogger(DocumentSearchService.class);

    private final VectorStore vectorStore;

    private final JdbcTemplate jdbcTemplate;

    public DocumentSearchService(VectorStore vectorStore, JdbcTemplate jdbcTemplate) {

        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }


    // 1. Search relevant documents

    public List<Document> search(String question, String fileName, String userId) {

        SearchRequest request = ownedSearch(userId, fileName).query(question).build();

        List<Document> documents = vectorStore.similaritySearch(request);

        if (documents == null || documents.isEmpty()) {

            log.warn("No matching documents found");

            return List.of();
        }

        log.info("Retrieved chunks: {}", documents.size());

        // Print similarity scores

        for (Document document : documents) {

            log.info("Page: {}, Chunk: {}, Similarity Score: {}", document.getMetadata().get("page_number"), document.getMetadata().get("chunk_index"), document.getScore());
        }

        return documents;
    }


    // 2. Retrieve neighbouring chunks

    public List<Document> getNeighbouringChunks(Document matched, String userId) {

        if (userId == null || userId.isBlank()) {

            throw new IllegalArgumentException("Missing authenticated owner");
        }

        if (matched == null) {
            return List.of();
        }

        Map<String, Object> metadata = matched.getMetadata();

        Object fileHash = metadata.get("file_hash");

        Object page = metadata.get("page_number");

        Object source = metadata.get("source");

        Object owner = metadata.get("userId");

        // Validate metadata and ownership

        if (fileHash == null || page == null || source == null || !userId.equals(owner)) {

            log.warn("Missing metadata or invalid document ownership");

            return List.of();
        }

        int pageNumber;

        try {

            pageNumber = Integer.parseInt(page.toString());

        } catch (NumberFormatException ex) {

            log.warn("Invalid page number");

            return List.of();
        }

        // Retrieve previous, current and next pages

        List<Document> neighbours = jdbcTemplate.query("""
                        
                        SELECT content,
                               metadata->>'source' AS source,
                               metadata->>'page_number' AS page_number,
                               metadata->>'chunk_index' AS chunk_index
                        
                        FROM public.vector_store
                        
                        WHERE metadata->>'userId' = ?
                        
                        AND metadata->>'file_hash' = ?
                        
                        AND metadata->>'source' = ?
                        
                        AND (metadata->>'page_number')::int
                            BETWEEN ? AND ?
                        
                        ORDER BY
                            (metadata->>'page_number')::int,
                            (metadata->>'chunk_index')::int
                        
                        LIMIT 12
                        
                        """,

                (rs, rowNum) -> new Document(

                        rs.getString("content"),

                        Map.of("source", rs.getString("source"),

                                "page_number", rs.getInt("page_number"),

                                "chunk_index", rs.getInt("chunk_index"),

                                "file_hash", fileHash.toString(),

                                "userId", userId)),

                // Correct SQL parameter order

                userId, fileHash.toString(), source.toString(), pageNumber - 1, pageNumber + 1);

        log.info("Neighbouring chunks retrieved: {}", neighbours.size());

        return neighbours;
    }


    // 3. Build user-specific vector search

    public static SearchRequest.Builder ownedSearch(String userId, String fileName) {

        if (userId == null || userId.isBlank()) {

            throw new IllegalArgumentException("Missing authenticated owner");
        }

        FilterExpressionBuilder filter = new FilterExpressionBuilder();

        var owner = filter.eq("userId", userId);

        var expression = (fileName == null || fileName.isBlank())

                ? owner.build()

                : filter.and(owner, filter.eq("source", fileName)).build();

        return SearchRequest.builder().topK(10).similarityThreshold(0.6).filterExpression(expression);
    }


    public List<Document> getFullDocument(String fileName, String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Missing authenticated user");
        }

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }

        String sql = """
                SELECT content,
                       metadata->>'source' AS source,
                       metadata->>'page_number' AS page_number,
                       metadata->>'chunk_index' AS chunk_index,
                       metadata->>'file_hash' AS file_hash
                FROM public.vector_store
                WHERE metadata->>'userId' = ?
                  AND metadata->>'source' = ?
                ORDER BY
                    (metadata->>'page_number')::int,
                    (metadata->>'chunk_index')::int
                """;

        List<Document> documents = jdbcTemplate.query(sql, (rs, rowNum) -> new Document(rs.getString("content"),
                Map.of("source", rs.getString("source"),
                        "page_number", rs.getInt("page_number"),
                        "chunk_index", rs.getInt("chunk_index"), "file_hash",
                        Objects.toString(rs.getString("file_hash"), ""), "userId", userId))
                        , userId, fileName);

        log.info("Full document chunks retrieved: {}", documents.size());

        return documents;
    }
}