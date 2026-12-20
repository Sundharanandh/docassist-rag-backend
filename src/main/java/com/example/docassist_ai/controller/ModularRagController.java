package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.ModularRagService;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/modular-rag")
public class ModularRagController {

    private final ModularRagService modularRagService;

    public ModularRagController(ModularRagService modularRagService) {

        this.modularRagService = modularRagService;
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody Map<String, String> request, Authentication authentication) {

        String question = request.get("question");
        String fileName = request.get("fileName");
        String userId = authentication.getName();

        String conversationId = request.get("conversationId");

        String answer = modularRagService.ask(question, fileName, conversationId,userId);

        return Map.of("question", question, "answer", answer, "conversationId", conversationId == null ? "" : conversationId);
    }


    public record StreamChunk(String text) {
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<StreamChunk> stream(@RequestBody Map<String, String> request,Authentication authentication) {

        String question = request.get("question");
        String fileName = request.get("fileName");
        String conversationId = request.get("conversationId");
        String userId = authentication.getName();

        return modularRagService.streamAnswer(question, fileName, conversationId,userId).map(StreamChunk::new);
    }
}
