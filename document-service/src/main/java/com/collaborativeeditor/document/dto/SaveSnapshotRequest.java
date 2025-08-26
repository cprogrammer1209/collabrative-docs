package com.collaborativeeditor.document.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SaveSnapshotRequest {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    private String content;
    
    private String contentDelta;
    
    private String version;
    
    private Boolean isAutoSave = false;
}
