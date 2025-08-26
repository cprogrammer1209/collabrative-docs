package com.collaborativeeditor.permission.controller;

import com.collaborativeeditor.common.dto.ApiResponse;
import com.collaborativeeditor.permission.dto.*;
import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.service.PermissionService;
import com.collaborativeeditor.permission.service.ShareInvitationService;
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
public class ShareController {

    private final PermissionService permissionService;
    private final ShareInvitationService shareInvitationService;

    @PostMapping("/{id}/share")
    public ResponseEntity<ApiResponse<ShareInvitationDto>> shareDocument(
            @PathVariable Long id,
            @Valid @RequestBody ShareDocumentRequest request) {
        Long userId = getCurrentUserId();
        request.setDocumentId(id);
        log.info("Sharing document {} with {} by user: {}", id, request.getEmail(), userId);
        
        ShareInvitationDto invitation = shareInvitationService.createInvitation(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invitation sent successfully", invitation));
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<ApiResponse<List<PermissionDto>>> getDocumentPermissions(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        log.info("Fetching permissions for document {} by user: {}", id, userId);
        
        List<PermissionDto> permissions = permissionService.getDocumentPermissions(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved successfully", permissions));
    }

    @GetMapping("/{id}/invitations")
    public ResponseEntity<ApiResponse<List<ShareInvitationDto>>> getDocumentInvitations(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        log.info("Fetching invitations for document {} by user: {}", id, userId);
        
        List<ShareInvitationDto> invitations = shareInvitationService.getDocumentInvitations(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Invitations retrieved successfully", invitations));
    }

    @PutMapping("/{documentId}/permissions/{userId}")
    public ResponseEntity<ApiResponse<Void>> updatePermission(
            @PathVariable Long documentId,
            @PathVariable Long userId,
            @RequestParam Permission.Role role) {
        Long updatedBy = getCurrentUserId();
        log.info("Updating permission for document {} user {} to role {} by: {}", 
                documentId, userId, role, updatedBy);
        
        permissionService.updatePermission(documentId, userId, role, updatedBy);
        return ResponseEntity.ok(ApiResponse.success("Permission updated successfully", null));
    }

    @DeleteMapping("/{documentId}/permissions/{userId}")
    public ResponseEntity<ApiResponse<Void>> revokePermission(
            @PathVariable Long documentId,
            @PathVariable Long userId) {
        Long revokedBy = getCurrentUserId();
        log.info("Revoking permission for document {} user {} by: {}", documentId, userId, revokedBy);
        
        permissionService.revokePermission(documentId, userId, revokedBy);
        return ResponseEntity.ok(ApiResponse.success("Permission revoked successfully", null));
    }

    @PostMapping("/invitations/accept")
    public ResponseEntity<ApiResponse<Void>> acceptInvitation(@Valid @RequestBody AcceptInvitationRequest request) {
        Long userId = getCurrentUserId();
        log.info("Accepting invitation by user: {}", userId);
        
        shareInvitationService.acceptInvitation(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Invitation accepted successfully", null));
    }

    @PostMapping("/invitations/{token}/decline")
    public ResponseEntity<ApiResponse<Void>> declineInvitation(@PathVariable String token) {
        log.info("Declining invitation with token: {}", token);
        
        shareInvitationService.declineInvitation(token);
        return ResponseEntity.ok(ApiResponse.success("Invitation declined successfully", null));
    }

    @DeleteMapping("/invitations/{token}")
    public ResponseEntity<ApiResponse<Void>> cancelInvitation(@PathVariable String token) {
        Long cancelledBy = getCurrentUserId();
        log.info("Cancelling invitation with token: {} by user: {}", token, cancelledBy);
        
        shareInvitationService.cancelInvitation(token, cancelledBy);
        return ResponseEntity.ok(ApiResponse.success("Invitation cancelled successfully", null));
    }

    @GetMapping("/my-invitations")
    public ResponseEntity<ApiResponse<List<ShareInvitationDto>>> getMyInvitations() {
        // TODO: Get user email from JWT token
        String userEmail = "user@example.com"; // Placeholder
        log.info("Fetching invitations for email: {}", userEmail);
        
        List<ShareInvitationDto> invitations = shareInvitationService.getUserInvitations(userEmail);
        return ResponseEntity.ok(ApiResponse.success("Invitations retrieved successfully", invitations));
    }

    @GetMapping("/my-permissions")
    public ResponseEntity<ApiResponse<List<PermissionDto>>> getMyPermissions() {
        Long userId = getCurrentUserId();
        log.info("Fetching permissions for user: {}", userId);
        
        List<PermissionDto> permissions = permissionService.getUserPermissions(userId);
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved successfully", permissions));
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // TODO: Extract user ID from JWT token properly
        return 1L; // Placeholder
    }
}
