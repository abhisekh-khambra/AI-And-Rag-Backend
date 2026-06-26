package com.aichat.backend.dto;

import com.aichat.backend.entity.DocumentStatus;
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
@Schema(description = "Uploaded knowledge document")
public class DocumentResponse {
    private Long id;
    private String filename;
    private String contentType;
    private Long fileSize;
    private DocumentStatus status;
    private Integer chunkCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
