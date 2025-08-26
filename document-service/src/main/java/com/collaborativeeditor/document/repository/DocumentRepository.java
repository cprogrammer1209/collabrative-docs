package com.collaborativeeditor.document.repository;

import com.collaborativeeditor.document.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    
    List<Document> findByOwnerIdAndActiveTrue(Long ownerId);
    
    Optional<Document> findByIdAndActiveTrue(Long id);
    
    @Query("SELECT d FROM Document d WHERE d.ownerId = :userId AND d.active = true ORDER BY d.updatedAt DESC")
    List<Document> findUserDocumentsOrderByUpdatedAt(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(d) FROM Document d WHERE d.ownerId = :userId AND d.active = true")
    Long countActiveDocumentsByOwner(@Param("userId") Long userId);
    
    boolean existsByIdAndOwnerId(Long id, Long ownerId);
}
