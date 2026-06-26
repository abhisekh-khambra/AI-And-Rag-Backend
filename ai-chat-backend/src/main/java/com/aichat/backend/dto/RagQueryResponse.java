package com.aichat.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagQueryResponse {
    private String query;
    private String answer;
    private List<RagSourceResponse> sources;
}
