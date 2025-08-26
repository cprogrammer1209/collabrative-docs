package com.collaborativeeditor.export.dto;

import com.collaborativeeditor.export.entity.ExportJob;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExportJobDto {
    private Long id;
    private Long documentId;
    private String documentTitle;
    private Long requestedBy;
    private String requestedByName;
    private ExportJob.ExportFormat format;
    private ExportJob.JobStatus status;
    private String filePath;
    private Long fileSize;
    private String downloadUrl;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
