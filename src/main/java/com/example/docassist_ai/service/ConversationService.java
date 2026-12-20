package com.example.docassist_ai.service;

import com.example.docassist_ai.util.FileHashUtils;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionAttributes;
import org.springframework.ai.session.SessionService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

    private final SessionService sessionService;
    private final JdbcTemplate jdbcTemplate;

    public ConversationService(SessionService sessionService, JdbcTemplate jdbcTemplate) {

        this.sessionService = sessionService;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Response DTOs

    public record ChatMessage(String role, String content) {
    }

    public record ConversationResponse(String conversationId, List<ChatMessage> messages) {
    }

    // Retrieve existing conversation or start a new one

    @Transactional
    public ConversationResponse openConversation(String userId, UUID documentId, boolean newChat) {

        // 1. Verify document ownership

        List<String> files = jdbcTemplate.query("""
                SELECT file_name
                FROM uploaded_documents
                WHERE id = ?
                AND user_id = ?
                FOR UPDATE
                """, (rs, rowNum) -> rs.getString("file_name"), documentId, userId);

        if (files.isEmpty()) {
            throw new AccessDeniedException("Document not accessible");
        }

        String fileName = files.get(0);

        // 2. Find existing conversation

        List<UUID> conversations = jdbcTemplate.query("""
                SELECT conversation_id
                FROM document_conversations
                WHERE user_id = ?
                AND document_id = ?
                """, (rs, rowNum) -> rs.getObject("conversation_id", UUID.class), userId, documentId);

        UUID conversationId;

        // 3. Create a new mapping when required

        if (newChat || conversations.isEmpty()) {

            conversationId = UUID.randomUUID();

            jdbcTemplate.update("""
                    INSERT INTO document_conversations
                        (user_id, document_id, conversation_id)
                    VALUES (?, ?, ?)
                    ON CONFLICT (user_id, document_id)
                    DO UPDATE SET
                        conversation_id = EXCLUDED.conversation_id,
                        created_at = CURRENT_TIMESTAMP
                    """, userId, documentId, conversationId);

            return new ConversationResponse(conversationId.toString(), List.of());
        }

        // 4. Retrieve existing conversation ID

        conversationId = conversations.get(0);

        String sessionId = generateSessionId(userId, conversationId.toString(), fileName);

        // 5. Retrieve previous messages

        List<ChatMessage> messages = jdbcTemplate.query("""
                SELECT e.message_type,
                       e.message_content
                FROM ai_session_event e
                JOIN ai_session s
                    ON s.id = e.session_id
                WHERE e.session_id = ?
                AND e.event_type = 'MESSAGE'
                AND e.message_type IN ('USER', 'ASSISTANT')
                AND e.message_content IS NOT NULL
                AND COALESCE(e.synthetic, false) = false
                AND (
                    s.expires_at IS NULL
                    OR s.expires_at > CURRENT_TIMESTAMP
                )
                ORDER BY e.seq ASC
                """, (rs, rowNum) -> new ChatMessage(rs.getString("message_type"), rs.getString("message_content")), sessionId);

        return new ConversationResponse(conversationId.toString(), messages);
    }

    // Existing Spring AI session management

    public String resolveSessionId(String userId, String conversationId, String fileName) {

        if (userId == null || userId.isBlank()) {
            throw new AccessDeniedException("Invalid authenticated user");
        }

        if (conversationId == null || conversationId.isBlank()) {

            throw new IllegalArgumentException("Conversation ID is required");
        }

        String sessionId = generateSessionId(userId, conversationId, fileName);

        Session session = sessionService.findOrCreate(CreateSessionRequest.builder().id(sessionId).metadata(SessionAttributes.PRINCIPAL_NAME, userId).build());

        Object owner = session.metadata().get(SessionAttributes.PRINCIPAL_NAME);

        if (!userId.equals(owner)) {
            throw new AccessDeniedException("Access denied to this conversation");
        }

        return session.id();
    }

    // Common session ID generation

    private String generateSessionId(String userId, String conversationId, String fileName) {

        String scope = fileName == null || fileName.isBlank() ? "ALL" : "FILE:" + fileName;

        String sessionKey = encode(userId) + encode(conversationId) + encode(scope);

        return FileHashUtils.generateHash(sessionKey.getBytes(StandardCharsets.UTF_8));
    }

    private String encode(String value) {
        return value.length() + ":" + value;
    }
}