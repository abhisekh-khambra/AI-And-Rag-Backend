package com.aichat.backend.service;

import com.aichat.backend.dto.ChatMessageResponse;
import com.aichat.backend.entity.ChatMessage;
import com.aichat.backend.entity.MessageRole;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public ChatMessageResponse toChatMessageResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .userMessage(message.getRole() == MessageRole.USER ? message.getContent() : null)
                .aiResponse(message.getRole() == MessageRole.AI ? message.getContent() : null)
                .createdAt(message.getCreatedAt())
                .build();
    }
}
