package com.aichat.backend.service;

import com.aichat.backend.dto.ChatMessageResponse;
import com.aichat.backend.dto.ChatSessionResponse;
import com.aichat.backend.dto.CreateChatSessionRequest;
import com.aichat.backend.entity.ChatMessage;
import com.aichat.backend.entity.ChatSession;
import com.aichat.backend.entity.MessageRole;
import com.aichat.backend.entity.User;
import com.aichat.backend.exception.ResourceNotFoundException;
import com.aichat.backend.repository.ChatMessageRepository;
import com.aichat.backend.repository.ChatSessionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ChatSessionService {

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserService userService;

    public ChatSessionResponse createChatSession(Long userId, CreateChatSessionRequest request) {
        log.info("Creating new chat session for user: {}", userId);
        
        User user = userService.findEntityById(userId);
        
        ChatSession session = ChatSession.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .messageCount(0)
                .build();

        ChatSession savedSession = chatSessionRepository.save(session);
        log.info("Chat session created with id: {}", savedSession.getId());

        return convertToDto(savedSession);
    }

    public ChatSessionResponse getChatSessionById(Long sessionId, Long userId) {
        log.info("Fetching chat session: {} for user: {}", sessionId, userId);
        
        ChatSession session = getOwnedSession(sessionId, userId);

        return convertToDto(session);
    }

    public Page<ChatSessionResponse> getUserChatSessions(Long userId, Pageable pageable) {
        log.info("Fetching chat sessions for user: {}", userId);
        
        return chatSessionRepository.findByUserId(userId, pageable)
                .map(this::convertToSummaryDto);
    }

    public void deleteChatSession(Long sessionId, Long userId) {
        log.info("Deleting chat session: {} for user: {}", sessionId, userId);
        
        ChatSession session = getOwnedSession(sessionId, userId);

        chatSessionRepository.delete(session);
        log.info("Chat session deleted with id: {}", sessionId);
    }

    public void deleteAllUserChatSessions(Long userId) {
        log.info("Deleting all chat sessions for user: {}", userId);
        
        chatSessionRepository.findByUserId(userId, Pageable.unpaged())
                .getContent()
                .forEach(session -> chatSessionRepository.delete(session));
        
        log.info("All chat sessions deleted for user: {}", userId);
    }

    public ChatSessionResponse convertToDto(ChatSession session) {
        List<ChatMessageResponse> messages = chatMessageRepository.findByChatSessionIdOrderByCreatedAt(session.getId()).stream()
                .map(this::convertMessageToDto)
                .collect(Collectors.toList());

        return ChatSessionResponse.builder()
                .id(session.getId())
                .title(session.getTitle())
                .description(session.getDescription())
                .messageCount(resolveMessageCount(session, messages.size()))
                .messages(messages)
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    private ChatSessionResponse convertToSummaryDto(ChatSession session) {
        return ChatSessionResponse.builder()
                .id(session.getId())
                .title(session.getTitle())
                .description(session.getDescription())
                .messageCount(resolveMessageCount(session, null))
                .messages(List.of())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    private Integer resolveMessageCount(ChatSession session, Integer loadedMessageCount) {
        if (session.getMessageCount() != null) {
            return session.getMessageCount();
        }
        if (loadedMessageCount != null) {
            return loadedMessageCount;
        }
        return chatMessageRepository.countByChatSessionId(session.getId()).intValue();
    }

    private ChatMessageResponse convertMessageToDto(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .sessionId(message.getChatSession().getId())
                .role(message.getRole().name())
                .content(message.getContent())
                .userMessage(message.getRole() == MessageRole.USER ? message.getContent() : null)
                .aiResponse(message.getRole() == MessageRole.AI ? message.getContent() : null)
                .createdAt(message.getCreatedAt())
                .build();
    }

    public Long getChatSessionCount(Long userId) {
        return chatSessionRepository.countByUserId(userId);
    }

    private ChatSession getOwnedSession(Long sessionId, Long userId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat session not found for current user with id: " + sessionId
                ));
    }
}
