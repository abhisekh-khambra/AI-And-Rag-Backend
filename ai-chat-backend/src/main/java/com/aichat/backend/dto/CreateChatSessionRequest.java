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
@Schema(description = "Create Chat Session Request DTO")
public class CreateChatSessionRequest {

    @NotBlank(message = "Title is required")
    @Schema(description = "Session title", example = "Python Programming Questions")
    private String title;

    @Schema(description = "Session description", example = "Discussing Python basics")
    private String description;
}
