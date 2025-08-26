package com.collaborativeeditor.permission.repository;

import com.collaborativeeditor.permission.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    Optional<Permission> findByDocumentIdAndUserIdAndActiveTrue(Long documentId, Long userId);
    
    List<Permission> findByDocumentIdAndActiveTrue(Long documentId);
    
    List<Permission> findByUserIdAndActiveTrue(Long userId);
    
    @Query("SELECT p FROM Permission p WHERE p.documentId = :documentId AND p.userId = :userId AND p.role = :role AND p.active = true")
    Optional<Permission> findByDocumentIdAndUserIdAndRole(
            @Param("documentId") Long documentId, 
            @Param("userId") Long userId, 
            @Param("role") Permission.Role role);
    
    @Query("SELECT COUNT(p) FROM Permission p WHERE p.documentId = :documentId AND p.active = true")
    Long countActivePermissionsByDocument(@Param("documentId") Long documentId);
    
    @Query("SELECT p FROM Permission p WHERE p.documentId = :documentId AND p.role = 'OWNER' AND p.active = true")
    Optional<Permission> findOwnerByDocument(@Param("documentId") Long documentId);
    
    boolean existsByDocumentIdAndUserIdAndActiveTrue(Long documentId, Long userId);
    
    void deleteByDocumentIdAndUserId(Long documentId, Long userId);
}
