package com.aichat.backend.service;

import com.aichat.backend.exception.AIServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIChatService {

    private final AIProviderService aiProviderService;
    private final ConversationMemoryService conversationMemoryService;
    private final RagService ragService;

    public String chat(Long sessionId, Long userId, String userMessage) {
        log.info("Generating AI response for session: {}", sessionId);
        String retrievedContext = ragService.buildChatRagContext(userId, userMessage, sessionId);

        try {
            String content = aiProviderService.generateText(conversationMemoryService.buildPromptMessages(sessionId, retrievedContext));
            if (!StringUtils.hasText(content)) {
                throw new AIServiceException("AI provider returned an empty response", HttpStatus.BAD_GATEWAY);
            }
            return content.trim();
        } catch (AIServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected AI generation failure for session {}: {}", sessionId, ex.getMessage(), ex);
            throw new AIServiceException("Unable to generate AI response. Please try again later.", HttpStatus.BAD_GATEWAY);
        }
    }

    public Flux<String> stream(Long sessionId, Long userId, String userMessage) {
        String retrievedContext = ragService.buildChatRagContext(userId, userMessage, sessionId);
        return Flux.just(aiProviderService.generateText(conversationMemoryService.buildPromptMessages(sessionId, retrievedContext)))
                .filter(StringUtils::hasText);
    }
}
