package com.example.sentiment.repository;

import com.example.sentiment.model.Conversation;
import com.example.sentiment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByUserOrderByCreatedAtDesc(User user);
}
