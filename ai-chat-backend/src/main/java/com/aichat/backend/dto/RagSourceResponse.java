package com.aichat.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagSourceResponse {
    private Long documentId;
    private Long chunkId;
    private String filename;
    private Integer chunkIndex;
    private Double score;
    private String content;
}
