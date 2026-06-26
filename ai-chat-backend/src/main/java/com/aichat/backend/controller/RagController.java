package com.aichat.backend.controller;

import com.aichat.backend.dto.*;
import com.aichat.backend.exception.UnauthorizedException;
import com.aichat.backend.service.RagService;
import com.aichat.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/rag", "/api/rag"})
@Tag(name = "RAG", description = "Document upload, ingestion, and retrieval augmented generation")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('USER')")
@Slf4j
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;
    private final UserService userService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload document", description = "Upload a PDF, TXT, DOC, or DOCX document for RAG")
    public ResponseEntity<ApiResponse<DocumentResponse>> upload(
            @RequestParam(name = "file", required = false) MultipartFile file,
            @RequestParam(name = "document", required = false) MultipartFile document,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        log.info("RAG upload called for user: {}", user.getEmail());
        DocumentResponse response = ragService.upload(user.getId(), file != null ? file : document);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Document uploaded successfully", HttpStatus.CREATED.value()));
    }

    @PostMapping("/ingest")
    @Operation(summary = "Ingest document", description = "Chunk the uploaded document, generate embeddings, and store vectors")
    public ResponseEntity<ApiResponse<DocumentResponse>> ingest(
            @RequestParam Long documentId,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        DocumentResponse response = ragService.ingest(user.getId(), documentId);
        return ResponseEntity.ok(ApiResponse.success(response, "Document ingested successfully"));
    }

    @PostMapping("/query")
    @Operation(summary = "Query RAG knowledge", description = "Retrieve relevant chunks and ask the AI with injected context")
    public ResponseEntity<ApiResponse<RagQueryResponse>> query(
            @Valid @RequestBody RagQueryRequest request,
            Authentication authentication) {
        UserDto user = getAuthenticatedUser(authentication);
        RagQueryResponse response = ragService.query(user.getId(), request.getQuery());
        return ResponseEntity.ok(ApiResponse.success(response, "RAG query completed successfully"));
    }

    private UserDto getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication is required");
        }
        return userService.getUserByEmail(authentication.getName());
    }
}
