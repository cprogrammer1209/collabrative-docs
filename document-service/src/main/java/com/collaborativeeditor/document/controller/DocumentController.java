package com.collaborativeeditor.document.controller;

import com.collaborativeeditor.common.dto.ApiResponse;
import com.collaborativeeditor.document.dto.*;
import com.collaborativeeditor.document.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    public ResponseEntity<ApiResponse<DocumentMetadataDto>> createDocument(
            @Valid @RequestBody CreateDocumentRequest request) {
        Long userId = getCurrentUserId();
        log.info("Creating document for user: {}", userId);
        
        DocumentMetadataDto document = documentService.createDocument(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document created successfully", document));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getUserDocuments() {
        Long userId = getCurrentUserId();
        log.info("Fetching documents for user: {}", userId);
        
        List<DocumentMetadataDto> documents = documentService.getUserDocuments(userId);
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved successfully", documents));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentContentDto>> getDocument(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        log.info("Fetching document {} for user: {}", id, userId);
        
        DocumentContentDto document = documentService.getDocument(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Document retrieved successfully", document));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<DocumentSnapshotDto>>> getDocumentHistory(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        log.info("Fetching history for document {} by user: {}", id, userId);
        
        List<DocumentSnapshotDto> history = documentService.getDocumentHistory(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Document history retrieved successfully", history));
    }

    @PostMapping("/{id}/snapshots")
    public ResponseEntity<ApiResponse<DocumentSnapshotDto>> saveSnapshot(
            @PathVariable Long id,
            @Valid @RequestBody SaveSnapshotRequest request) {
        Long userId = getCurrentUserId();
        request.setDocumentId(id);
        log.info("Saving snapshot for document {} by user: {}", id, userId);
        
        DocumentSnapshotDto snapshot = documentService.saveSnapshot(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Snapshot saved successfully", snapshot));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        log.info("Deleting document {} by user: {}", id, userId);
        
        documentService.deleteDocument(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // TODO: Extract user ID from JWT token properly
        // For now, returning a placeholder - this should be implemented with proper JWT parsing
        return 1L;
    }
}
