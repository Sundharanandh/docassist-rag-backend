package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/embeddings")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping
    public Map<String, Object> generateEmbedding(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        float[] embedding = embeddingService.generateEmbedding(text);
        return Map.of("text", text, "dimensions", embedding.length, "embedding", embedding);
    }

    @PostMapping("/compare")
    public Map<String, Object> compare(@RequestBody Map<String, String> request) {
        String text1 = request.get("text1");
        String text2 = request.get("text2");
        double similarity = embeddingService.compareTexts(text1, text2);
        return Map.of("text1", text1, "text2", text2, "similarity", similarity);
    }
}