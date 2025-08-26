package com.collaborativeeditor.export.dto;

import com.collaborativeeditor.export.entity.ExportJob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportJobMessage {
    private Long jobId;
    private Long documentId;
    private String documentTitle;
    private Long requestedBy;
    private ExportJob.ExportFormat format;
    private String documentContent;
    private String options;
}
