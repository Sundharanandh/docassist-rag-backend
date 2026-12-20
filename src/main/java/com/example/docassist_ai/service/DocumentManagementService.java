package com.example.docassist_ai.service;


import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentManagementService {

    private final JdbcTemplate jdbcTemplate;

    public DocumentManagementService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1. Fetch documents belonging to the logged-in user

    public List<Map<String, Object>> getMyDocuments(String userId) {

        return jdbcTemplate.queryForList("""
                SELECT id,
                       file_name,
                       total_chunks,
                       uploaded_at
                FROM public.uploaded_documents
                WHERE user_id = ?
                ORDER BY uploaded_at DESC
                """, userId);
    }

    // 2. Delete document and its embeddings

    @Transactional
    public Map<String, Object> deleteDocument(UUID documentId, String userId) {

        // Verify document ownership

        List<String> hashes = jdbcTemplate.queryForList("""
                SELECT file_hash
                FROM public.uploaded_documents
                WHERE id = ?
                AND user_id = ?
                FOR UPDATE
                """, String.class, documentId, userId);

        if (hashes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }

        String fileHash = hashes.get(0);

        // Delete chunks and embeddings

        int deletedChunks = jdbcTemplate.update("""
                DELETE FROM public.vector_store
                WHERE metadata->>'userId' = ?
                AND metadata->>'file_hash' = ?
                """, userId, fileHash);

        // Delete document registration

        int deletedDocuments = jdbcTemplate.update("""
                DELETE FROM public.uploaded_documents
                WHERE id = ?
                AND user_id = ?
                """, documentId, userId);

        if (deletedDocuments != 1) {
            throw new IllegalStateException("Document deletion failed");
        }

        return Map.of("message", "Document deleted successfully", "documentId", documentId, "deletedChunks", deletedChunks);
    }
}
