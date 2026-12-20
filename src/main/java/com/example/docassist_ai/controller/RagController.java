package com.example.docassist_ai.controller;

import com.example.docassist_ai.dto.RagResponse;
import com.example.docassist_ai.service.RagService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public RagResponse ask(@RequestBody Map<String, String> request, Authentication authentication) {

        String question = request.get("question");
        String fileName = request.get("fileName");
        String userId = authentication.getName();
        return ragService.ask(question, fileName,userId);
    }
}