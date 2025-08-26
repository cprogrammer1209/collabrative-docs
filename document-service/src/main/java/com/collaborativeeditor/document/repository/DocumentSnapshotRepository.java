package com.collaborativeeditor.document.repository;

import com.collaborativeeditor.document.entity.DocumentSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentSnapshotRepository extends JpaRepository<DocumentSnapshot, Long> {
    
    List<DocumentSnapshot> findByDocumentIdOrderByTimestampDesc(Long documentId);
    
    @Query("SELECT ds FROM DocumentSnapshot ds WHERE ds.document.id = :documentId ORDER BY ds.timestamp DESC LIMIT 1")
    Optional<DocumentSnapshot> findLatestByDocumentId(@Param("documentId") Long documentId);
    
    @Query("SELECT ds FROM DocumentSnapshot ds WHERE ds.document.id = :documentId AND ds.timestamp BETWEEN :startTime AND :endTime ORDER BY ds.timestamp DESC")
    List<DocumentSnapshot> findByDocumentIdAndTimestampBetween(
            @Param("documentId") Long documentId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT COUNT(ds) FROM DocumentSnapshot ds WHERE ds.document.id = :documentId")
    Long countByDocumentId(@Param("documentId") Long documentId);
    
    void deleteByDocumentId(Long documentId);
}
