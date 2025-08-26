package com.collaborativeeditor.collaboration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollaborationSession {
    
    private Long documentId;
    private Set<Long> activeUsers;
    private LocalDateTime lastActivity;
    private String currentVersion;
    private Integer operationCount;
}
