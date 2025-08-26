package com.collaborativeeditor.permission.dto;

import com.collaborativeeditor.permission.entity.Permission;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PermissionDto {
    private Long id;
    private Long documentId;
    private Long userId;
    private String userEmail;
    private String userName;
    private Permission.Role role;
    private Long grantedBy;
    private String grantedByName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
