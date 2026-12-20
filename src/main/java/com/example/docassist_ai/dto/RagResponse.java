package com.example.docassist_ai.dto;


import java.util.List;

public record RagResponse(String question, String answer, List<Source> sources) {

    public record Source(String id, String fileName, Integer pageNumber, Integer chunkIndex) {
    }
}
