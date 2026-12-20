package com.example.docassist_ai.controller;


import com.example.docassist_ai.service.DocumentManagementService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentManagementController {

    private final DocumentManagementService service;

    public DocumentManagementController(DocumentManagementService service) {

        this.service = service;
    }

    @GetMapping
    public List<Map<String, Object>> getMyDocuments(Authentication authentication) {

        String userId = authentication.getName();

        return service.getMyDocuments(userId);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteDocument(@PathVariable("id") UUID id, Authentication authentication) {

        String userId = authentication.getName();

        return service.deleteDocument(id, userId);
    }
}
