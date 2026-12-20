package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.DocumentSearchService;
import org.springframework.ai.document.Document;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final DocumentSearchService searchService;

    public SearchController(DocumentSearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping
    public List<Document> search(@RequestBody Map<String, String> request, Authentication authentication) {
        String question = request.get("question");
        String fileName = request.get("fileName");
        String userId = authentication.getName();
        return searchService.search(question, fileName, userId);
    }
}
