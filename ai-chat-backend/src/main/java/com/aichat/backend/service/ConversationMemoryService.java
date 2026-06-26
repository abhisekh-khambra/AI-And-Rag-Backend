package com.aichat.backend.service;

import com.aichat.backend.entity.ChatMessage;
import com.aichat.backend.entity.MessageRole;
import com.aichat.backend.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationMemoryService {

    private static final String SYSTEM_PROMPT = """
            You are a helpful, conversational AI assistant inside an authenticated chat application.
            Use the provided chat history as memory for this session.
            If retrieved knowledge is present, answer from it when relevant and say when the knowledge does not contain the answer.
            Keep answers clear, practical, and natural.
            """;

    private final ChatMessageRepository chatMessageRepository;

    @Value("${app.ai.memory.max-messages:20}")
    private int maxContextMessages;

    public List<Message> buildPromptMessages(Long sessionId, String retrievedContext) {
        List<ChatMessage> history = chatMessageRepository.findByChatSessionIdOrderByCreatedAt(sessionId);
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(retrievedContext)));

        for (ChatMessage chatMessage : recentMessages(history)) {
            if (chatMessage.getRole() == MessageRole.USER) {
                messages.add(new UserMessage(chatMessage.getContent()));
            } else {
                messages.add(new AssistantMessage(chatMessage.getContent()));
            }
        }
        return messages;
    }

    public String buildMemoryTranscript(Long sessionId) {
        StringBuilder transcript = new StringBuilder();
        for (ChatMessage message : recentMessages(chatMessageRepository.findByChatSessionIdOrderByCreatedAt(sessionId))) {
            transcript.append(message.getRole() == MessageRole.USER ? "User: " : "Assistant: ")
                    .append(message.getContent())
                    .append("\n");
        }
        return transcript.toString();
    }

    private String buildSystemPrompt(String retrievedContext) {
        if (!StringUtils.hasText(retrievedContext)) {
            return SYSTEM_PROMPT;
        }
        return SYSTEM_PROMPT + "\nRetrieved knowledge:\n" + retrievedContext;
    }

    private List<ChatMessage> recentMessages(List<ChatMessage> history) {
        int fromIndex = Math.max(0, history.size() - Math.max(1, maxContextMessages));
        return history.subList(fromIndex, history.size());
    }
}
