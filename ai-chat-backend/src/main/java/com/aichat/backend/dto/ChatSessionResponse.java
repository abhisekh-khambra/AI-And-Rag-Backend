package com.aichat.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Chat Session Response DTO")
public class ChatSessionResponse {

    @Schema(description = "Chat Session ID")
    private Long id;

    @Schema(description = "Session title")
    private String title;

    @Schema(description = "Session description")
    private String description;

    @JsonProperty("message_count")
    @Schema(description = "Total messages in session")
    private Integer messageCount;

    @Schema(description = "Chat messages")
    private List<ChatMessageResponse> messages;

    @JsonProperty("created_at")
    @Schema(description = "Session creation time")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    @Schema(description = "Last update time")
    private LocalDateTime updatedAt;
}
