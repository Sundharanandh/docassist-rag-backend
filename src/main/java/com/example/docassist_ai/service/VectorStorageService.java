package com.example.docassist_ai.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VectorStorageService {

    private final VectorStore vectorStore;

    public VectorStorageService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void save(String text) {
        Document document = new Document(text, Map.of("source", "manual-input"));
        vectorStore.add(List.of(document));
    }
}