package com.collaborativeeditor.permission.repository;

import com.collaborativeeditor.permission.entity.ShareInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShareInvitationRepository extends JpaRepository<ShareInvitation, Long> {
    
    Optional<ShareInvitation> findByInvitationToken(String invitationToken);
    
    List<ShareInvitation> findByDocumentIdAndStatus(Long documentId, ShareInvitation.InvitationStatus status);
    
    List<ShareInvitation> findByInvitedEmailAndStatus(String invitedEmail, ShareInvitation.InvitationStatus status);
    
    @Query("SELECT si FROM ShareInvitation si WHERE si.documentId = :documentId AND si.invitedEmail = :email AND si.status = 'PENDING'")
    Optional<ShareInvitation> findPendingInvitation(@Param("documentId") Long documentId, @Param("email") String email);
    
    @Query("SELECT si FROM ShareInvitation si WHERE si.expiresAt < :now AND si.status = 'PENDING'")
    List<ShareInvitation> findExpiredInvitations(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(si) FROM ShareInvitation si WHERE si.documentId = :documentId AND si.status = 'PENDING'")
    Long countPendingInvitationsByDocument(@Param("documentId") Long documentId);
    
    boolean existsByDocumentIdAndInvitedEmailAndStatus(Long documentId, String invitedEmail, ShareInvitation.InvitationStatus status);
}
