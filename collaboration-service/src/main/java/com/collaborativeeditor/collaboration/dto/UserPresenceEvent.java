package com.collaborativeeditor.collaboration.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPresenceEvent {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private String username;
    
    @NotNull(message = "Status is required")
    private PresenceStatus status;
    
    private String color; // User's assigned color
    
    private Long timestamp;
    
    public enum PresenceStatus {
        JOINED, LEFT, TYPING, IDLE
    }
}
