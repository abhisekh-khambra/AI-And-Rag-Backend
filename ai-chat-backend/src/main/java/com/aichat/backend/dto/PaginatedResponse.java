package com.aichat.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Paginated Response DTO")
public class PaginatedResponse<T> {

    @Schema(description = "Content items")
    private List<T> content;

    @JsonProperty("total_elements")
    @Schema(description = "Total number of elements")
    private long totalElements;

    @JsonProperty("total_pages")
    @Schema(description = "Total number of pages")
    private int totalPages;

    @JsonProperty("current_page")
    @Schema(description = "Current page number (0-indexed)")
    private int currentPage;

    @JsonProperty("page_size")
    @Schema(description = "Page size")
    private int pageSize;

    @Schema(description = "Is last page")
    private boolean isLast;

    @Schema(description = "Is first page")
    private boolean isFirst;

    public static <T> PaginatedResponse<T> fromPage(Page<T> page) {
        return PaginatedResponse.<T>builder()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .isLast(page.isLast())
                .isFirst(page.isFirst())
                .build();
    }
}
