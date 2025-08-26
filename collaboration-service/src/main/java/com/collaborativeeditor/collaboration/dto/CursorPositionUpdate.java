package com.collaborativeeditor.collaboration.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursorPositionUpdate {
    
    @NotNull(message = "Document ID is required")
    private Long documentId;
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private String username;
    
    @NotNull(message = "Cursor position is required")
    private Integer cursorPosition;
    
    private Integer selectionStart;
    
    private Integer selectionEnd;
    
    private String color; // User's cursor color
    
    private Long timestamp;
}
