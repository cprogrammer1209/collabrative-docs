package com.collaborativeeditor.permission.dto;

import com.collaborativeeditor.permission.entity.Permission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareDocumentRequest {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotNull(message = "Role is required")
    private Permission.Role role;
    
    private String message;
}
