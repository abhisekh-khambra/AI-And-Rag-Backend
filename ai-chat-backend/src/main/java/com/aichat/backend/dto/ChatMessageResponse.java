package com.aichat.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Chat Message Response DTO")
public class ChatMessageResponse {

    @Schema(description = "Message ID")
    private Long id;

    @Schema(description = "Chat session ID")
    private Long sessionId;

    @Schema(description = "Message role: USER or AI")
    private String role;

    @Schema(description = "Raw message content")
    private String content;

    @Schema(description = "User message content")
    private String userMessage;

    @Schema(description = "AI response content")
    private String aiResponse;

    @JsonProperty("created_at")
    @Schema(description = "Message creation time")
    private LocalDateTime createdAt;
}
