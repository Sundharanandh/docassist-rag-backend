package com.example.docassist_ai.controller;


import com.example.docassist_ai.service.VectorStorageService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/vectors")
public class VectorController {

    private final VectorStorageService vectorService;

    public VectorController(VectorStorageService vectorService) {
        this.vectorService = vectorService;
    }

    @PostMapping("/save")
    public String save(@RequestBody Map<String, String> request) {

        vectorService.save(request.get("text"));

        return "Document stored successfully";
    }
}