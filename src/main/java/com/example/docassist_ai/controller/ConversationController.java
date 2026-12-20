package com.example.docassist_ai.controller;

import com.example.docassist_ai.service.ConversationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {

        this.conversationService = conversationService;
    }

    @PostMapping("/{documentId}/open")
    public ConversationService.ConversationResponse open(@PathVariable UUID documentId, Authentication authentication) {

        return conversationService.openConversation(authentication.getName(), documentId, false);
    }

    @PostMapping("/{documentId}/new")
    public ConversationService.ConversationResponse newChat(@PathVariable UUID documentId, Authentication authentication) {

        return conversationService.openConversation(authentication.getName(), documentId, true);
    }
}