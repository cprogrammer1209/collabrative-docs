package com.collaborativeeditor.permission.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "share_invitations", indexes = {
    @Index(name = "idx_invitation_document", columnList = "document_id"),
    @Index(name = "idx_invitation_email", columnList = "invited_email"),
    @Index(name = "idx_invitation_token", columnList = "invitation_token")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShareInvitation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "document_id", nullable = false)
    private Long documentId;
    
    @Column(name = "invited_email", nullable = false, length = 100)
    private String invitedEmail;
    
    @Column(name = "invited_by", nullable = false)
    private Long invitedBy;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Permission.Role role;
    
    @Column(name = "invitation_token", unique = true, nullable = false)
    private String invitationToken;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private InvitationStatus status = InvitationStatus.PENDING;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum InvitationStatus {
        PENDING, ACCEPTED, DECLINED, EXPIRED
    }
}
