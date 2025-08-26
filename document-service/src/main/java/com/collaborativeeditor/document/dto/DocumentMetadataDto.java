package com.collaborativeeditor.document.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentMetadataDto {
    private Long id;
    private String title;
    private String description;
    private Long ownerId;
    private String ownerName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long snapshotCount;
    private String latestVersion;
}
