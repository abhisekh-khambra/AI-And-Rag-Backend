package com.aichat.backend.repository;

import com.aichat.backend.entity.EmbeddingVector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmbeddingVectorRepository extends JpaRepository<EmbeddingVector, Long> {
}
