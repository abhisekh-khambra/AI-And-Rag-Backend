package com.aichat.backend.service;

import com.aichat.backend.dto.DocumentResponse;
import com.aichat.backend.dto.RagQueryResponse;
import com.aichat.backend.dto.RagSourceResponse;
import com.aichat.backend.entity.*;
import com.aichat.backend.exception.AIServiceException;
import com.aichat.backend.exception.ResourceNotFoundException;
import com.aichat.backend.repository.DocumentChunkRepository;
import com.aichat.backend.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class RagService {

    private static final int CHUNK_SIZE = 1_200;
    private static final int CHUNK_OVERLAP = 150;

    private final KnowledgeDocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final UserService userService;
    private final DocumentExtractionService documentExtractionService;
    private final EmbeddingService embeddingService;
    private final VectorSearchService vectorSearchService;
    private final ConversationMemoryService conversationMemoryService;
    private final AIProviderService aiProviderService;

    public DocumentResponse upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document file is required");
        }

        String extractedText = documentExtractionService.extractText(file);
        if (!StringUtils.hasText(extractedText)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded document does not contain extractable text");
        }

        KnowledgeDocument document = KnowledgeDocument.builder()
                .user(userService.findEntityById(userId))
                .filename(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .extractedText(extractedText)
                .status(DocumentStatus.UPLOADED)
                .chunkCount(0)
                .build();

        return toDto(documentRepository.save(document));
    }

    public DocumentResponse ingest(Long userId, Long documentId) {
        KnowledgeDocument document = getOwnedDocument(userId, documentId);
        document.getChunks().clear();

        List<String> chunks = chunk(document.getExtractedText());
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = DocumentChunk.builder()
                    .document(document)
                    .chunkIndex(i)
                    .content(chunks.get(i))
                    .build();
            float[] vector = embeddingService.embed(chunk.getContent());
            EmbeddingVector embedding = EmbeddingVector.builder()
                    .chunk(chunk)
                    .dimensions(vector.length)
                    .vectorJson(embeddingService.toJson(vector))
                    .model(embeddingService.modelName())
                    .build();
            chunk.setEmbedding(embedding);
            document.getChunks().add(chunk);
        }

        document.setChunkCount(chunks.size());
        document.setStatus(DocumentStatus.INGESTED);
        return toDto(documentRepository.save(document));
    }

    @Transactional(readOnly = true)
    public RagQueryResponse query(Long userId, String query) {
        List<RagSourceResponse> sources = vectorSearchService.search(userId, query);
        if (sources.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No ingested document chunks found for this query. Upload a document, then call /api/rag/ingest with the documentId before querying."
            );
        }

        String retrievedContext = sourcesToContext(sources);
        String promptText = """
                Answer the user question using the retrieved knowledge below.
                If the knowledge is insufficient, say what is missing.

                Retrieved knowledge:
                %s

                User question:
                %s
                """.formatted(retrievedContext, query);

        String answer = generateAnswer(promptText);
        return RagQueryResponse.builder()
                .query(query)
                .answer(answer)
                .sources(sources)
                .build();
    }

    private String generateAnswer(String promptText) {
        try {
            String answer = aiProviderService.generateText(promptText);
            if (!StringUtils.hasText(answer)) {
                throw new AIServiceException("AI provider returned an empty response", HttpStatus.BAD_GATEWAY);
            }
            return answer;
        } catch (AIServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            String providerMessage = sanitizeProviderMessage(rootCauseMessage(ex));
            HttpStatus status = resolveProviderStatus(providerMessage);
            log.error("RAG AI query failed: {}", providerMessage, ex);
            throw new AIServiceException("AI provider request failed: " + providerMessage, status);
        }
    }

    private String rootCauseMessage(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return StringUtils.hasText(root.getMessage()) ? root.getMessage() : root.getClass().getSimpleName();
    }

    private String sanitizeProviderMessage(String message) {
        if (!StringUtils.hasText(message)) {
            return "Unknown provider error";
        }
        return message.replaceAll("sk-[A-Za-z0-9_\\-]+", "sk-***");
    }

    private HttpStatus resolveProviderStatus(String message) {
        String normalized = message == null ? "" : message.toLowerCase();
        if (normalized.contains("429") || normalized.contains("quota") || normalized.contains("rate limit")
                || normalized.contains("rate_limit")) {
            return HttpStatus.TOO_MANY_REQUESTS;
        }
        if (normalized.contains("401") || normalized.contains("unauthorized") || normalized.contains("invalid api key")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (normalized.contains("403") || normalized.contains("permission")) {
            return HttpStatus.FORBIDDEN;
        }
        if (normalized.contains("400") || normalized.contains("404") || normalized.contains("model")
                || normalized.contains("base url")) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.BAD_GATEWAY;
    }

    @Transactional(readOnly = true)
    public String buildChatRagContext(Long userId, String message, Long sessionId) {
        String query = conversationMemoryService.buildMemoryTranscript(sessionId) + "\nCurrent user message: " + message;
        return vectorSearchService.buildRetrievedContext(userId, query);
    }

    private KnowledgeDocument getOwnedDocument(Long userId, Long documentId) {
        return documentRepository.findByIdAndUserId(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found for current user with id: " + documentId));
    }

    private List<String> chunk(String text) {
        String normalized = text.replaceAll("\\s+", " ").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + CHUNK_SIZE);
            chunks.add(normalized.substring(start, end).trim());
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(0, end - CHUNK_OVERLAP);
        }
        return chunks;
    }

    private String sourcesToContext(List<RagSourceResponse> sources) {
        StringBuilder builder = new StringBuilder();
        for (RagSourceResponse source : sources) {
            builder.append("Source: ")
                    .append(source.getFilename())
                    .append(" chunk ")
                    .append(source.getChunkIndex())
                    .append("\n")
                    .append(source.getContent())
                    .append("\n\n");
        }
        return builder.toString();
    }

    private DocumentResponse toDto(KnowledgeDocument document) {
        return DocumentResponse.builder()
                .id(document.getId())
                .filename(document.getFilename())
                .contentType(document.getContentType())
                .fileSize(document.getFileSize())
                .status(document.getStatus())
                .chunkCount(document.getChunkCount())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}
