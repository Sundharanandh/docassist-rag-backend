package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.AdvisorRagService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/advisor-rag")
public class AdvisorRagController {

    private final AdvisorRagService advisorRagService;

    public AdvisorRagController(AdvisorRagService advisorRagService) {

        this.advisorRagService = advisorRagService;
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody Map<String, String> request, Authentication authentication) {

        String question = request.get("question");
        String fileName = request.get("fileName");
        String userId=authentication.getName();

        String answer = advisorRagService.ask(question, fileName,userId);

        return Map.of("question", question, "answer", answer);
    }
}

