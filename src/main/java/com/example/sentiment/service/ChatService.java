package com.example.sentiment.service;

import com.example.sentiment.model.Conversation;
import com.example.sentiment.model.Message;
import com.example.sentiment.model.User;
import com.example.sentiment.repository.ConversationRepository;
import com.example.sentiment.repository.MessageRepository;
import com.example.sentiment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ChatService {

    private final WebClient webClient;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    public ChatService(WebClient.Builder webClientBuilder,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            UserRepository userRepository) {
        this.webClient = webClientBuilder.baseUrl(GEMINI_API_URL).build();
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    public Conversation createConversation(String username, String title) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Conversation conversation = new Conversation(user, title);
        return conversationRepository.save(conversation);
    }

    public List<Conversation> getUserConversations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return conversationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Conversation getConversation(Long conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
    }

    public String processMessage(String username, Long conversationId, String userMessage) {
        Conversation conversation;
        if (conversationId == null) {
            // Create new conversation with the first message as title (truncated)
            String title = userMessage.length() > 30 ? userMessage.substring(0, 30) + "..." : userMessage;
            conversation = createConversation(username, title);
        } else {
            conversation = getConversation(conversationId);
        }

        // Save User Message
        Message userMsgEntity = new Message(conversation, userMessage, "user");
        messageRepository.save(userMsgEntity);

        // Get AI Response
        String aiResponse = getChatResponse(userMessage);

        // Save AI Message
        Message aiMsgEntity = new Message(conversation, aiResponse, "bot");
        messageRepository.save(aiMsgEntity);

        return aiResponse;
    }

    // Helper to get the conversation ID after processing (for new chats)
    public Long getLastConversationId(String username) {
        List<Conversation> chats = getUserConversations(username);
        return chats.isEmpty() ? null : chats.get(0).getId();
    }

    private String getChatResponse(String message) {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", message)))));

        try {
            Map response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("candidates")) {
                List candidates = (List) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map candidate = (Map) candidates.get(0);
                    Map content = (Map) candidate.get("content");
                    List parts = (List) content.get("parts");
                    if (!parts.isEmpty()) {
                        Map part = (Map) parts.get(0);
                        return (String) part.get("text");
                    }
                }
            }
            return "I'm sorry, I couldn't understand that.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with AI service: " + e.getMessage();
        }
    }
}
