package com.collaborativeeditor.document.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentSnapshotDto {
    private Long id;
    private Long documentId;
    private String content;
    private String contentDelta;
    private String version;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime timestamp;
    private Boolean isAutoSave;
}
