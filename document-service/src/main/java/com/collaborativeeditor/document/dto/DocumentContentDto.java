package com.collaborativeeditor.document.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentContentDto {
    private Long documentId;
    private String title;
    private String content;
    private String contentDelta;
    private String version;
    private Long ownerId;
    private LocalDateTime lastModified;
    private Boolean canEdit;
    private Boolean canView;
}
