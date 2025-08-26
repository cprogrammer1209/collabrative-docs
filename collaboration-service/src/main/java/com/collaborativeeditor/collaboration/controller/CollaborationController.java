package com.collaborativeeditor.collaboration.controller;

import com.collaborativeeditor.collaboration.dto.*;
import com.collaborativeeditor.collaboration.service.CollaborationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CollaborationController {

    private final CollaborationService collaborationService;

    @MessageMapping("/doc/{docId}/edit")
    public void handleDocumentOperation(
            @DestinationVariable Long docId,
            @Valid @Payload DocumentOperation operation,
            Principal principal) {
        
        log.info("Received document operation for document: {} from user: {}", docId, principal.getName());
        
        // Set document ID and user info from path and principal
        operation.setDocumentId(docId);
        operation.setUsername(principal.getName());
        // TODO: Extract actual user ID from JWT token
        operation.setUserId(1L); // Placeholder
        
        collaborationService.processDocumentOperation(operation);
    }

    @MessageMapping("/doc/{docId}/cursor")
    public void handleCursorUpdate(
            @DestinationVariable Long docId,
            @Valid @Payload CursorPositionUpdate cursorUpdate,
            Principal principal) {
        
        log.debug("Received cursor update for document: {} from user: {}", docId, principal.getName());
        
        // Set document ID and user info
        cursorUpdate.setDocumentId(docId);
        cursorUpdate.setUsername(principal.getName());
        // TODO: Extract actual user ID from JWT token
        cursorUpdate.setUserId(1L); // Placeholder
        
        collaborationService.processCursorUpdate(cursorUpdate);
    }

    @MessageMapping("/doc/{docId}/join")
    public void handleUserJoin(
            @DestinationVariable Long docId,
            Principal principal,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("User joining document: {} - user: {}", docId, principal.getName());
        
        // TODO: Extract actual user ID from JWT token
        Long userId = 1L; // Placeholder
        String username = principal.getName();
        
        // Store session info
        headerAccessor.getSessionAttributes().put("documentId", docId);
        headerAccessor.getSessionAttributes().put("userId", userId);
        headerAccessor.getSessionAttributes().put("username", username);
        
        collaborationService.processUserJoin(docId, userId, username);
    }

    @MessageMapping("/doc/{docId}/leave")
    public void handleUserLeave(
            @DestinationVariable Long docId,
            Principal principal) {
        
        log.info("User leaving document: {} - user: {}", docId, principal.getName());
        
        // TODO: Extract actual user ID from JWT token
        Long userId = 1L; // Placeholder
        String username = principal.getName();
        
        collaborationService.processUserLeave(docId, userId, username);
    }
}
