package com.collaborativeeditor.export.dto;

import com.collaborativeeditor.export.entity.ExportJob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportNotification {
    private Long jobId;
    private Long userId;
    private Long documentId;
    private String documentTitle;
    private ExportJob.ExportFormat format;
    private ExportJob.JobStatus status;
    private String downloadUrl;
    private String errorMessage;
}
