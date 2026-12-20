package com.example.docassist_ai.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

@Service
public class AdvisorRagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public AdvisorRagService(ChatClient.Builder builder, VectorStore vectorStore) {

        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    public String ask(String question, String fileName,String userId) {

        // 1. Configure retrieval
        var searchBuilder = SearchRequest.builder().topK(10).similarityThreshold(0.6);

        // 2. Optional metadata filtering
        if (fileName != null && !fileName.isBlank()) {

            FilterExpressionBuilder filter = new FilterExpressionBuilder();

            searchBuilder.filterExpression(filter.eq("source", fileName).build());
        }

        // 3. Create QuestionAnswerAdvisor
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(DocumentSearchService
                .ownedSearch(userId, fileName)
                .build()).build();

        // 4. Execute advisor-based RAG
        System.out.println("Starting advisor RAG request");

        long startTime = System.currentTimeMillis();

        String answer = chatClient.prompt()
                .system("""
                You are a document assistant.
                Answer using the retrieved context.
                Do not invent information.
                """)
                .advisors(advisor, new SimpleLoggerAdvisor())
                .user(question)
                .call()
                .content();

        long endTime = System.currentTimeMillis();

        System.out.println("Advisor RAG completed");
        System.out.println("Total time: "
                + (endTime - startTime) + " ms");

        return answer;
    }
}
