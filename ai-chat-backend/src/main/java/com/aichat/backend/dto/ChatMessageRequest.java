package com.aichat.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Chat Message Request DTO")
public class ChatMessageRequest {

    @Schema(description = "Chat session ID. Required for POST /chat/message; ignored when session ID is in the URL.")
    private Long sessionId;

    @NotBlank(message = "Content is required")
    @Schema(description = "User message content")
    private String content;
}
