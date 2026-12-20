package com.example.docassist_ai.exception;

import com.example.docassist_ai.service.EmbeddingWriter;
import com.google.genai.errors.ApiException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(int status, String error, String message, LocalDateTime timestamp) {
    }
    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Handle Gemini API errors

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleGeminiException(ApiException ex) {

        log.error("========== GEMINI ERROR ==========");

        log.error("Gemini HTTP Code: {}", ex.code());

        log.error("Gemini Status: {}", ex.status());

        log.error("Exception Type: {}", ex.getClass().getSimpleName());

        log.error("==================================");

        if (ex.code() == 429) {

            ErrorResponse response = new ErrorResponse(429, "TOO_MANY_REQUESTS", "AI quota exceeded. Retry later.", LocalDateTime.now());

            return ResponseEntity.status(429).header("Retry-After", "60").body(response);
        }

        ErrorResponse response = new ErrorResponse(502, "AI_SERVICE_ERROR", "Unable to communicate with AI service.", LocalDateTime.now());

        return ResponseEntity.status(502).body(response);
    }
    // 2. Handle concurrent uploads and cooldown

    @ExceptionHandler(EmbeddingWriter.UploadBusyException.class)
    public ResponseEntity<ErrorResponse> handleUploadBusy() {

        ErrorResponse response = new ErrorResponse(429, "UPLOAD_BUSY", "Upload temporarily unavailable. Please retry later.", LocalDateTime.now());

        return ResponseEntity.status(429).header("Retry-After", "60").body(response);
    }

    // 3. Handle invalid input

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidInput(IllegalArgumentException ex) {

        ErrorResponse response = new ErrorResponse(400, "BAD_REQUEST", "Invalid request or document.", LocalDateTime.now());

        return ResponseEntity.badRequest().body(response);
    }

    // 4. Handle oversized files

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileSize() {

        ErrorResponse response = new ErrorResponse(413, "FILE_TOO_LARGE", "File exceeds the allowed upload size.", LocalDateTime.now());

        return ResponseEntity.status(413).body(response);
    }

    // 5. Handle login failures

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {

        log.error("===== AUTHENTICATION ERROR =====");

        log.error("Exception Type: {}", ex.getClass().getSimpleName());

        log.error("===============================");

        ErrorResponse response = new ErrorResponse(401, "UNAUTHORIZED", "Invalid username or password.", LocalDateTime.now());

        return ResponseEntity.status(401).body(response);
    }
}