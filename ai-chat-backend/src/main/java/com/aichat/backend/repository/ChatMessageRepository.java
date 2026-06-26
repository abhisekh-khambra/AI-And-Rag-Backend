package com.aichat.backend.repository;

import com.aichat.backend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByChatSessionId(Long chatSessionId);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.chatSession.id = :sessionId ORDER BY cm.createdAt ASC, cm.id ASC")
    List<ChatMessage> findByChatSessionIdOrderByCreatedAt(@Param("sessionId") Long sessionId);
    
    Long countByChatSessionId(Long chatSessionId);
}
