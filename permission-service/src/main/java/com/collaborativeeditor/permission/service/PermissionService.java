package com.collaborativeeditor.permission.service;

import com.collaborativeeditor.common.exception.ResourceNotFoundException;
import com.collaborativeeditor.permission.dto.PermissionDto;
import com.collaborativeeditor.permission.dto.ShareDocumentRequest;
import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.mapper.PermissionMapper;
import com.collaborativeeditor.permission.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Transactional
    public PermissionDto shareDocument(ShareDocumentRequest request, Long grantedBy) {
        log.info("Sharing document {} with user email: {} by user: {}", 
                request.getDocumentId(), request.getEmail(), grantedBy);
        
        // Check if granter has permission to share
        if (!hasPermission(request.getDocumentId(), grantedBy, Permission.Role.OWNER) &&
            !hasPermission(request.getDocumentId(), grantedBy, Permission.Role.EDITOR)) {
            throw new IllegalArgumentException("You don't have permission to share this document");
        }
        
        // TODO: Get user ID by email (would need user service integration)
        Long userId = 1L; // Placeholder
        
        // Check if permission already exists
        Permission existingPermission = permissionRepository
                .findByDocumentIdAndUserIdAndActiveTrue(request.getDocumentId(), userId)
                .orElse(null);
        
        if (existingPermission != null) {
            // Update existing permission
            existingPermission.setRole(request.getRole());
            existingPermission.setGrantedBy(grantedBy);
            Permission savedPermission = permissionRepository.save(existingPermission);
            log.info("Updated existing permission for document: {}", request.getDocumentId());
            return permissionMapper.toDto(savedPermission);
        } else {
            // Create new permission
            Permission permission = Permission.builder()
                    .documentId(request.getDocumentId())
                    .userId(userId)
                    .role(request.getRole())
                    .grantedBy(grantedBy)
                    .active(true)
                    .build();
            
            Permission savedPermission = permissionRepository.save(permission);
            log.info("Created new permission for document: {}", request.getDocumentId());
            return permissionMapper.toDto(savedPermission);
        }
    }

    public boolean checkPermission(Long documentId, Long userId, Permission.Role requiredRole) {
        Permission permission = permissionRepository
                .findByDocumentIdAndUserIdAndActiveTrue(documentId, userId)
                .orElse(null);
        
        if (permission == null) {
            return false;
        }
        
        // Check role hierarchy: OWNER > EDITOR > VIEWER
        return hasRequiredRole(permission.getRole(), requiredRole);
    }

    public boolean hasPermission(Long documentId, Long userId, Permission.Role role) {
        return permissionRepository
                .findByDocumentIdAndUserIdAndRole(documentId, userId, role)
                .isPresent();
    }

    public boolean hasAnyPermission(Long documentId, Long userId) {
        return permissionRepository.existsByDocumentIdAndUserIdAndActiveTrue(documentId, userId);
    }

    public List<PermissionDto> getDocumentPermissions(Long documentId, Long requesterId) {
        log.info("Fetching permissions for document: {} by user: {}", documentId, requesterId);
        
        // Check if requester has permission to view permissions
        if (!hasAnyPermission(documentId, requesterId)) {
            throw new IllegalArgumentException("You don't have permission to view document permissions");
        }
        
        List<Permission> permissions = permissionRepository.findByDocumentIdAndActiveTrue(documentId);
        return permissions.stream()
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<PermissionDto> getUserPermissions(Long userId) {
        log.info("Fetching permissions for user: {}", userId);
        
        List<Permission> permissions = permissionRepository.findByUserIdAndActiveTrue(userId);
        return permissions.stream()
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void revokePermission(Long documentId, Long userId, Long revokedBy) {
        log.info("Revoking permission for document: {} user: {} by: {}", documentId, userId, revokedBy);
        
        // Check if revoker has permission to revoke
        if (!hasPermission(documentId, revokedBy, Permission.Role.OWNER)) {
            throw new IllegalArgumentException("Only document owner can revoke permissions");
        }
        
        // Cannot revoke owner permission
        if (hasPermission(documentId, userId, Permission.Role.OWNER)) {
            throw new IllegalArgumentException("Cannot revoke owner permission");
        }
        
        Permission permission = permissionRepository
                .findByDocumentIdAndUserIdAndActiveTrue(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));
        
        permission.setActive(false);
        permissionRepository.save(permission);
        
        log.info("Permission revoked for document: {} user: {}", documentId, userId);
    }

    @Transactional
    public void updatePermission(Long documentId, Long userId, Permission.Role newRole, Long updatedBy) {
        log.info("Updating permission for document: {} user: {} to role: {} by: {}", 
                documentId, userId, newRole, updatedBy);
        
        // Check if updater has permission to update
        if (!hasPermission(documentId, updatedBy, Permission.Role.OWNER)) {
            throw new IllegalArgumentException("Only document owner can update permissions");
        }
        
        Permission permission = permissionRepository
                .findByDocumentIdAndUserIdAndActiveTrue(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));
        
        permission.setRole(newRole);
        permission.setGrantedBy(updatedBy);
        permissionRepository.save(permission);
        
        log.info("Permission updated for document: {} user: {}", documentId, userId);
    }

    @Transactional
    public void createOwnerPermission(Long documentId, Long ownerId) {
        log.info("Creating owner permission for document: {} user: {}", documentId, ownerId);
        
        Permission ownerPermission = Permission.builder()
                .documentId(documentId)
                .userId(ownerId)
                .role(Permission.Role.OWNER)
                .grantedBy(ownerId)
                .active(true)
                .build();
        
        permissionRepository.save(ownerPermission);
        log.info("Owner permission created for document: {}", documentId);
    }

    private boolean hasRequiredRole(Permission.Role userRole, Permission.Role requiredRole) {
        // Role hierarchy: OWNER > EDITOR > VIEWER
        return switch (requiredRole) {
            case VIEWER -> userRole == Permission.Role.OWNER || 
                          userRole == Permission.Role.EDITOR || 
                          userRole == Permission.Role.VIEWER;
            case EDITOR -> userRole == Permission.Role.OWNER || 
                          userRole == Permission.Role.EDITOR;
            case OWNER -> userRole == Permission.Role.OWNER;
        };
    }
}
