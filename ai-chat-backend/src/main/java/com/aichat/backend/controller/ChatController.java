package com.aichat.backend.controller;

import com.aichat.backend.dto.*;
import com.aichat.backend.exception.UnauthorizedException;
import com.aichat.backend.service.ChatMessageService;
import com.aichat.backend.service.ChatSessionService;
import com.aichat.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping({"/chat", "/api/chat"})
@Tag(name = "Chat Management", description = "Chat sessions and messages endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('USER')")
@Slf4j
public class ChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private ChatMessageService chatMessageService;

    @Autowired
    private UserService userService;

    @PostMapping("/sessions")
    @Operation(summary = "Create new chat session", description = "Create a new chat session for the authenticated user")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> createChatSession(
            @Valid @RequestBody CreateChatSessionRequest request,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Create chat session endpoint called for user: {}", user.getEmail());

        ChatSessionResponse session = chatSessionService.createChatSession(user.getId(), request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(session, "Chat session created successfully", HttpStatus.CREATED.value()));
    }

    @GetMapping("/sessions")
    @Operation(summary = "Get user's chat sessions", description = "Get all chat sessions for the authenticated user with pagination")
    public ResponseEntity<ApiResponse<Page<ChatSessionResponse>>> getUserChatSessions(
            Pageable pageable,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Get user chat sessions endpoint called for user: {}", user.getEmail());

        Page<ChatSessionResponse> sessions = chatSessionService.getUserChatSessions(user.getId(), pageable);
        
        return ResponseEntity.ok(ApiResponse.success(sessions, "Chat sessions retrieved successfully"));
    }

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get chat session details", description = "Get detailed information about a specific chat session")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> getChatSession(
            @PathVariable Long sessionId,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Get chat session endpoint called for session: {} and user: {}", sessionId, user.getEmail());

        ChatSessionResponse session = chatSessionService.getChatSessionById(sessionId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(session, "Chat session retrieved successfully"));
    }

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Delete chat session", description = "Delete a specific chat session")
    public ResponseEntity<ApiResponse<Void>> deleteChatSession(
            @PathVariable Long sessionId,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Delete chat session endpoint called for session: {} and user: {}", sessionId, user.getEmail());

        chatSessionService.deleteChatSession(sessionId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(null, "Chat session deleted successfully"));
    }

    @DeleteMapping("/sessions")
    @Operation(summary = "Delete all chat sessions", description = "Delete all chat sessions for the authenticated user")
    public ResponseEntity<ApiResponse<Void>> deleteAllChatSessions(
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Delete all chat sessions endpoint called for user: {}", user.getEmail());

        chatSessionService.deleteAllUserChatSessions(user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(null, "All chat sessions deleted successfully"));
    }

    @PostMapping("/sessions/{sessionId}/messages")
    @Operation(summary = "Send message", description = "Send a message to the AI and get response")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            @PathVariable Long sessionId,
            @Valid @RequestBody ChatMessageRequest request,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Send message endpoint called for session: {} and user: {}", sessionId, user.getEmail());

        ChatMessageResponse response = chatMessageService.sendMessage(sessionId, user.getId(), request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Message sent successfully", HttpStatus.CREATED.value()));
    }

    @PostMapping("/message")
    @Operation(summary = "Send message", description = "Send a message using sessionId from request body")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessageWithSessionInBody(
            @Valid @RequestBody ChatMessageRequest request,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        if (request.getSessionId() == null) {
            throw new IllegalArgumentException("sessionId is required");
        }
        log.info("Send message endpoint called for session: {} and user: {}", request.getSessionId(), user.getEmail());

        ChatMessageResponse response = chatMessageService.sendMessage(request.getSessionId(), user.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Message sent successfully", HttpStatus.CREATED.value()));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    @Operation(summary = "Get chat messages", description = "Get all messages for a specific chat session")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getChatMessages(
            @PathVariable Long sessionId,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Get chat messages endpoint called for session: {} and user: {}", sessionId, user.getEmail());

        List<ChatMessageResponse> messages = chatMessageService.getChatHistory(sessionId, user.getId());

        return ResponseEntity.ok(ApiResponse.success(messages, "Chat messages retrieved successfully"));
    }

    @GetMapping("/sessions/{sessionId}/history")
    @Operation(summary = "Get chat history", description = "Get message history for a specific chat session")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getChatHistory(
            @PathVariable Long sessionId,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("Get chat history endpoint called for session: {} and user: {}", sessionId, user.getEmail());

        List<ChatMessageResponse> history = chatMessageService.getChatHistory(sessionId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(history, "Chat history retrieved successfully"));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream AI response", description = "Send a message and stream the AI response with Server Sent Events")
    public SseEmitter streamMessage(
            @RequestParam Long sessionId,
            @RequestParam String message,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        ChatMessageRequest request = ChatMessageRequest.builder()
                .sessionId(sessionId)
                .content(message)
                .build();
        return chatMessageService.streamMessage(sessionId, user.getId(), request);
    }

    private UserDto getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication is required");
        }
        return userService.getUserByEmail(authentication.getName());
    }
}
