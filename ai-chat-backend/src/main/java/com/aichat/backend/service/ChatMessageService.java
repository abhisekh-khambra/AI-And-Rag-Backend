package com.aichat.backend.service;

import com.aichat.backend.dto.ChatMessageRequest;
import com.aichat.backend.dto.ChatMessageResponse;
import com.aichat.backend.entity.ChatMessage;
import com.aichat.backend.entity.ChatSession;
import com.aichat.backend.entity.MessageRole;
import com.aichat.backend.exception.ResourceNotFoundException;
import com.aichat.backend.repository.ChatMessageRepository;
import com.aichat.backend.repository.ChatSessionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ChatMessageService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private AIChatService aiChatService;

    public ChatMessageResponse sendMessage(Long sessionId, Long userId, ChatMessageRequest request) {
        log.info("Processing message for session: {} and user: {}", sessionId, userId);

        ChatSession session = getOwnedSession(sessionId, userId);

        ChatMessage userMessage = ChatMessage.builder()
                .chatSession(session)
                .role(MessageRole.USER)
                .content(request.getContent())
                .build();

        ChatMessage savedUserMessage = chatMessageRepository.saveAndFlush(userMessage);
        log.info("Saved user message id: {} for session: {}", savedUserMessage.getId(), sessionId);

        String aiResponse = aiChatService.chat(sessionId, userId, savedUserMessage.getContent());
        log.info("Received AI response for session: {}", sessionId);

        ChatMessage aiMessage = ChatMessage.builder()
                .chatSession(session)
                .role(MessageRole.AI)
                .content(aiResponse)
                .build();

        ChatMessage savedAiMessage = chatMessageRepository.saveAndFlush(aiMessage);
        Long messageCount = chatMessageRepository.countByChatSessionId(sessionId);
        session.setMessageCount(messageCount.intValue());
        chatSessionRepository.save(session);
        log.info("Saved AI message id: {} for session: {}. Total messages: {}", savedAiMessage.getId(), sessionId, messageCount);

        return ChatMessageResponse.builder()
                .id(savedAiMessage.getId())
                .sessionId(sessionId)
                .role(savedAiMessage.getRole().name())
                .content(savedAiMessage.getContent())
                .userMessage(savedUserMessage.getContent())
                .aiResponse(aiResponse)
                .createdAt(savedAiMessage.getCreatedAt())
                .build();
    }

    public SseEmitter streamMessage(Long sessionId, Long userId, ChatMessageRequest request) {
        log.info("Streaming message for session: {} and user: {}", sessionId, userId);
        ChatSession session = getOwnedSession(sessionId, userId);

        ChatMessage savedUserMessage = chatMessageRepository.saveAndFlush(ChatMessage.builder()
                .chatSession(session)
                .role(MessageRole.USER)
                .content(request.getContent())
                .build());

        SseEmitter emitter = new SseEmitter(0L);
        AtomicReference<StringBuilder> accumulated = new AtomicReference<>(new StringBuilder());

        aiChatService.stream(sessionId, userId, savedUserMessage.getContent())
                .subscribe(token -> sendToken(emitter, accumulated.get(), token),
                        emitter::completeWithError,
                        () -> {
                            String aiResponse = accumulated.get().toString();
                            ChatMessage aiMessage = chatMessageRepository.saveAndFlush(ChatMessage.builder()
                                    .chatSession(session)
                                    .role(MessageRole.AI)
                                    .content(aiResponse)
                                    .build());
                            Long messageCount = chatMessageRepository.countByChatSessionId(sessionId);
                            session.setMessageCount(messageCount.intValue());
                            chatSessionRepository.save(session);
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("complete")
                                        .data(ChatMessageResponse.builder()
                                                .id(aiMessage.getId())
                                                .sessionId(sessionId)
                                                .role(aiMessage.getRole().name())
                                                .content(aiResponse)
                                                .userMessage(savedUserMessage.getContent())
                                                .aiResponse(aiResponse)
                                                .createdAt(aiMessage.getCreatedAt())
                                                .build()));
                            } catch (IOException ex) {
                                emitter.completeWithError(ex);
                                return;
                            }
                            emitter.complete();
                        });

        return emitter;
    }

    public List<ChatMessageResponse> getChatHistory(Long sessionId, Long userId) {
        log.info("Fetching chat history for session: {} and user: {}", sessionId, userId);

        getOwnedSession(sessionId, userId);

        return chatMessageRepository.findByChatSessionIdOrderByCreatedAt(sessionId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getMessageCount(Long sessionId) {
        return chatMessageRepository.countByChatSessionId(sessionId);
    }

    private ChatSession getOwnedSession(Long sessionId, Long userId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat session not found for current user with id: " + sessionId
                ));
    }

    private ChatMessageResponse convertToDto(ChatMessage message) {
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

    private void sendToken(SseEmitter emitter, StringBuilder accumulated, String token) {
        accumulated.append(token);
        try {
            emitter.send(SseEmitter.event().name("token").data(token));
        } catch (IOException ex) {
            emitter.completeWithError(ex);
        }
    }
}
