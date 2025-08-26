package com.collaborativeeditor.collaboration.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentOperation {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private String username;
    
    @NotNull(message = "Operation data is required")
    private String operationData; // Quill.js Delta format
    
    private String operationType; // INSERT, DELETE, RETAIN, FORMAT
    
    private Long timestamp;
    
    private String version;
}
