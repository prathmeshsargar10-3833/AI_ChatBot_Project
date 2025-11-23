package com.example.sentiment.controller;

import com.example.sentiment.model.Conversation;
import com.example.sentiment.service.ChatService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chat")
    public String chatPage() {
        return "chat";
    }

    @PostMapping("/api/chat")
    @ResponseBody
    public Map<String, Object> chat(@RequestBody Map<String, Object> payload, Authentication authentication) {
        String message = (String) payload.get("message");
        Long conversationId = payload.get("conversationId") != null
                ? Long.valueOf(payload.get("conversationId").toString())
                : null;
        String username = authentication.getName();

        String response = chatService.processMessage(username, conversationId, message);
        Long updatedConversationId = conversationId != null ? conversationId
                : chatService.getLastConversationId(username);

        return Map.of("response", response, "conversationId", updatedConversationId);
    }

    @GetMapping("/api/history")
    @ResponseBody
    public List<Conversation> getHistory(Authentication authentication) {
        return chatService.getUserConversations(authentication.getName());
    }

    @GetMapping("/api/history/{id}")
    @ResponseBody
    public Conversation getConversation(@PathVariable Long id) {
        return chatService.getConversation(id);
    }
}
