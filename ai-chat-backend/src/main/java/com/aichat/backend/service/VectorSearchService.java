package com.aichat.backend.service;

import com.aichat.backend.dto.RagSourceResponse;
import com.aichat.backend.entity.DocumentChunk;
import com.aichat.backend.repository.DocumentChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VectorSearchService {

    private final DocumentChunkRepository documentChunkRepository;
    private final EmbeddingService embeddingService;

    @Value("${app.rag.max-results:5}")
    private int maxResults;

    public List<RagSourceResponse> search(Long userId, String query) {
        float[] queryVector = embeddingService.embed(query);
        return documentChunkRepository.findSearchableChunksByUserId(userId).stream()
                .map(chunk -> toSource(chunk, cosineSimilarity(queryVector, embeddingService.fromJson(chunk.getEmbedding().getVectorJson()))))
                .filter(source -> source.getScore() > 0.0d)
                .sorted(Comparator.comparing(RagSourceResponse::getScore).reversed())
                .limit(Math.max(1, maxResults))
                .toList();
    }

    public String buildRetrievedContext(Long userId, String query) {
        StringBuilder builder = new StringBuilder();
        for (RagSourceResponse source : search(userId, query)) {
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

    private RagSourceResponse toSource(DocumentChunk chunk, double score) {
        return RagSourceResponse.builder()
                .documentId(chunk.getDocument().getId())
                .chunkId(chunk.getId())
                .filename(chunk.getDocument().getFilename())
                .chunkIndex(chunk.getChunkIndex())
                .score(score)
                .content(chunk.getContent())
                .build();
    }

    private double cosineSimilarity(float[] left, float[] right) {
        int dimensions = Math.min(left.length, right.length);
        double dot = 0;
        double leftMagnitude = 0;
        double rightMagnitude = 0;
        for (int i = 0; i < dimensions; i++) {
            dot += left[i] * right[i];
            leftMagnitude += left[i] * left[i];
            rightMagnitude += right[i] * right[i];
        }
        if (leftMagnitude == 0 || rightMagnitude == 0) {
            return 0;
        }
        return dot / (Math.sqrt(leftMagnitude) * Math.sqrt(rightMagnitude));
    }
}
