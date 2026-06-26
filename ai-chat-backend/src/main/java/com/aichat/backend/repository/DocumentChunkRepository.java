package com.aichat.backend.repository;

import com.aichat.backend.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {
    List<DocumentChunk> findByDocumentIdOrderByChunkIndex(Long documentId);

    @Query("""
            SELECT dc FROM DocumentChunk dc
            JOIN FETCH dc.document d
            JOIN FETCH dc.embedding e
            WHERE d.user.id = :userId
            """)
    List<DocumentChunk> findSearchableChunksByUserId(@Param("userId") Long userId);
}
