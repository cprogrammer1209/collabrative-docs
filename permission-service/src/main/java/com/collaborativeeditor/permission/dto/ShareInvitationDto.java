package com.collaborativeeditor.permission.dto;

import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.entity.ShareInvitation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShareInvitationDto {
    private Long id;
    private Long documentId;
    private String documentTitle;
    private String invitedEmail;
    private Long invitedBy;
    private String invitedByName;
    private Permission.Role role;
    private String invitationToken;
    private ShareInvitation.InvitationStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime createdAt;
}
