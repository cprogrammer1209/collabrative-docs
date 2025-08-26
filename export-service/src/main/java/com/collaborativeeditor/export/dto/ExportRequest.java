package com.collaborativeeditor.export.dto;

import com.collaborativeeditor.export.entity.ExportJob;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExportRequest {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    @NotNull(message = "Export format is required")
    private ExportJob.ExportFormat format;
    
    private String options; // JSON string for format-specific options
}
