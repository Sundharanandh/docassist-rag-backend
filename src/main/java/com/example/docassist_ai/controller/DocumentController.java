package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.DocumentIngestionService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentIngestionService ingestionService;

    public DocumentController(DocumentIngestionService ingestionService) {

        this.ingestionService = ingestionService;
    }

    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file, Authentication authentication) throws IOException {

        // Get authenticated user
        String userId = authentication.getName();

        int chunks = ingestionService.ingestPdf(file, userId);

        return Map.of("userId", userId, "fileName", file.getOriginalFilename(), "chunks", chunks, "message", chunks == 0 ? "PDF already uploaded" : "PDF processed successfully");
    }
}