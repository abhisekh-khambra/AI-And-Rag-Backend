package com.aichat.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private static final int FALLBACK_DIMENSIONS = 384;

    private final ObjectProvider<EmbeddingModel> embeddingModelProvider;
    private final ObjectMapper objectMapper;

    public float[] embed(String text) {
        EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
        if (embeddingModel != null && StringUtils.hasText(text)) {
            return normalize(embeddingModel.embed(text));
        }
        return normalize(fallbackEmbedding(text));
    }

    public String modelName() {
        EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
        return embeddingModel == null ? "local-hash-embedding" : embeddingModel.getClass().getSimpleName();
    }

    public String toJson(float[] vector) {
        try {
            return objectMapper.writeValueAsString(vector);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to serialize embedding vector", ex);
        }
    }

    public float[] fromJson(String json) {
        try {
            List<Float> values = objectMapper.readValue(json, new TypeReference<>() {});
            float[] vector = new float[values.size()];
            for (int i = 0; i < values.size(); i++) {
                vector[i] = values.get(i);
            }
            return vector;
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to parse embedding vector", ex);
        }
    }

    private float[] fallbackEmbedding(String text) {
        float[] vector = new float[FALLBACK_DIMENSIONS];
        if (!StringUtils.hasText(text)) {
            return vector;
        }
        Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(StringUtils::hasText)
                .forEach(token -> vector[Math.floorMod(hash(token), FALLBACK_DIMENSIONS)] += 1.0f);
        return vector;
    }

    private int hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return ((digest[0] & 0xff) << 24) | ((digest[1] & 0xff) << 16) | ((digest[2] & 0xff) << 8) | (digest[3] & 0xff);
        } catch (NoSuchAlgorithmException ex) {
            return token.hashCode();
        }
    }

    private float[] normalize(float[] vector) {
        double sum = 0;
        for (float value : vector) {
            sum += value * value;
        }
        if (sum == 0) {
            return vector;
        }
        float magnitude = (float) Math.sqrt(sum);
        for (int i = 0; i < vector.length; i++) {
            vector[i] = vector[i] / magnitude;
        }
        return vector;
    }
}
