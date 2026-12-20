package com.example.docassist_ai.service;

import com.example.docassist_ai.util.FileHashUtils;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final EmbeddingWriter embeddingWriter;
    private final JdbcTemplate jdbcTemplate;

    public DocumentIngestionService(
            EmbeddingWriter embeddingWriter,
            JdbcTemplate jdbcTemplate) {

        this.embeddingWriter = embeddingWriter;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(rollbackFor = Exception.class)
    public int ingestPdf(MultipartFile file, String userId) throws IOException {

        // 1. Validate file
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // 2. Validate user
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Invalid user");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        // 3. Generate SHA-256 hash
        String fileHash = FileHashUtils.generateHash(file.getBytes());

        // 4. Check duplicate for the same user
        int inserted = jdbcTemplate.update("""
                INSERT INTO public.uploaded_documents
                    (user_id, file_name, file_hash)
                VALUES (?, ?, ?)
                ON CONFLICT (user_id, file_hash)
                DO NOTHING
                """, userId, fileName, fileHash);

        // 5. Skip duplicate file
        if (inserted == 0) {
            return 0;
        }

        // 6. Extract PDF text
        PagePdfDocumentReader reader = new PagePdfDocumentReader(file.getResource());

        List<Document> documents = reader.get();

        // 7. Split into chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(500).withChunkOverlap(100).build();

        List<Document> chunks = splitter.apply(documents);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException("No readable text found");
        }

        // 8. Add user-specific metadata
        chunks.forEach(chunk -> {

            chunk.getMetadata().put("userId", userId);

            chunk.getMetadata().put("source", fileName);

            chunk.getMetadata().put("file_hash", fileHash);

            chunk.getMetadata().put("chunk_size", 500);

            chunk.getMetadata().put("chunk_overlap", 100);
        });

        // 9. Generate embeddings and store
        embeddingWriter.add(chunks);

        // 10. Update chunk count
        jdbcTemplate.update("""
                UPDATE public.uploaded_documents
                SET total_chunks = ?
                WHERE user_id = ?
                  AND file_hash = ?
                """, chunks.size(), userId, fileHash);

        return chunks.size();
    }
}