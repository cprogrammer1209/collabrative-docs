package com.collaborativeeditor.permission.service;

import com.collaborativeeditor.common.exception.ResourceNotFoundException;
import com.collaborativeeditor.permission.dto.AcceptInvitationRequest;
import com.collaborativeeditor.permission.dto.ShareDocumentRequest;
import com.collaborativeeditor.permission.dto.ShareInvitationDto;
import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.entity.ShareInvitation;
import com.collaborativeeditor.permission.mapper.PermissionMapper;
import com.collaborativeeditor.permission.repository.ShareInvitationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShareInvitationService {

    private final ShareInvitationRepository invitationRepository;
    private final PermissionService permissionService;
    private final PermissionMapper permissionMapper;
    // TODO: Add EmailService for sending invitation emails

    @Transactional
    public ShareInvitationDto createInvitation(ShareDocumentRequest request, Long invitedBy) {
        log.info("Creating invitation for document {} to email: {} by user: {}", 
                request.getDocumentId(), request.getEmail(), invitedBy);
        
        // Check if inviter has permission to share
        if (!permissionService.hasPermission(request.getDocumentId(), invitedBy, Permission.Role.OWNER) &&
            !permissionService.hasPermission(request.getDocumentId(), invitedBy, Permission.Role.EDITOR)) {
            throw new IllegalArgumentException("You don't have permission to share this document");
        }
        
        // Check if there's already a pending invitation
        if (invitationRepository.existsByDocumentIdAndInvitedEmailAndStatus(
                request.getDocumentId(), request.getEmail(), ShareInvitation.InvitationStatus.PENDING)) {
            throw new IllegalArgumentException("Invitation already sent to this email");
        }
        
        // Create invitation
        ShareInvitation invitation = ShareInvitation.builder()
                .documentId(request.getDocumentId())
                .invitedEmail(request.getEmail())
                .invitedBy(invitedBy)
                .role(request.getRole())
                .invitationToken(generateInvitationToken())
                .status(ShareInvitation.InvitationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7)) // 7 days expiry
                .build();
        
        ShareInvitation savedInvitation = invitationRepository.save(invitation);
        
        // TODO: Send invitation email
        // emailService.sendInvitationEmail(savedInvitation, request.getMessage());
        
        log.info("Invitation created with token: {}", savedInvitation.getInvitationToken());
        return permissionMapper.toDto(savedInvitation);
    }

    @Transactional
    public void acceptInvitation(AcceptInvitationRequest request, Long userId) {
        log.info("Accepting invitation with token: {} by user: {}", request.getInvitationToken(), userId);
        
        ShareInvitation invitation = invitationRepository.findByInvitationToken(request.getInvitationToken())
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        // Check invitation status and expiry
        if (invitation.getStatus() != ShareInvitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer valid");
        }
        
        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus(ShareInvitation.InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new IllegalArgumentException("Invitation has expired");
        }
        
        // TODO: Verify that the accepting user's email matches the invitation email
        
        // Create permission
        ShareDocumentRequest shareRequest = new ShareDocumentRequest();
        shareRequest.setDocumentId(invitation.getDocumentId());
        shareRequest.setEmail(invitation.getInvitedEmail());
        shareRequest.setRole(invitation.getRole());
        
        permissionService.shareDocument(shareRequest, invitation.getInvitedBy());
        
        // Update invitation status
        invitation.setStatus(ShareInvitation.InvitationStatus.ACCEPTED);
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
        
        log.info("Invitation accepted for document: {}", invitation.getDocumentId());
    }

    @Transactional
    public void declineInvitation(String invitationToken) {
        log.info("Declining invitation with token: {}", invitationToken);
        
        ShareInvitation invitation = invitationRepository.findByInvitationToken(invitationToken)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        if (invitation.getStatus() != ShareInvitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer valid");
        }
        
        invitation.setStatus(ShareInvitation.InvitationStatus.DECLINED);
        invitationRepository.save(invitation);
        
        log.info("Invitation declined for document: {}", invitation.getDocumentId());
    }

    public List<ShareInvitationDto> getDocumentInvitations(Long documentId, Long requesterId) {
        log.info("Fetching invitations for document: {} by user: {}", documentId, requesterId);
        
        // Check if requester has permission to view invitations
        if (!permissionService.hasAnyPermission(documentId, requesterId)) {
            throw new IllegalArgumentException("You don't have permission to view document invitations");
        }
        
        List<ShareInvitation> invitations = invitationRepository
                .findByDocumentIdAndStatus(documentId, ShareInvitation.InvitationStatus.PENDING);
        
        return invitations.stream()
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<ShareInvitationDto> getUserInvitations(String email) {
        log.info("Fetching invitations for email: {}", email);
        
        List<ShareInvitation> invitations = invitationRepository
                .findByInvitedEmailAndStatus(email, ShareInvitation.InvitationStatus.PENDING);
        
        return invitations.stream()
                .filter(invitation -> invitation.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelInvitation(String invitationToken, Long cancelledBy) {
        log.info("Cancelling invitation with token: {} by user: {}", invitationToken, cancelledBy);
        
        ShareInvitation invitation = invitationRepository.findByInvitationToken(invitationToken)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        // Check if canceller has permission
        if (!permissionService.hasPermission(invitation.getDocumentId(), cancelledBy, Permission.Role.OWNER) &&
            !invitation.getInvitedBy().equals(cancelledBy)) {
            throw new IllegalArgumentException("You don't have permission to cancel this invitation");
        }
        
        if (invitation.getStatus() != ShareInvitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }
        
        invitation.setStatus(ShareInvitation.InvitationStatus.DECLINED);
        invitationRepository.save(invitation);
        
        log.info("Invitation cancelled for document: {}", invitation.getDocumentId());
    }

    @Transactional
    public void cleanupExpiredInvitations() {
        log.info("Cleaning up expired invitations");
        
        List<ShareInvitation> expiredInvitations = invitationRepository
                .findExpiredInvitations(LocalDateTime.now());
        
        for (ShareInvitation invitation : expiredInvitations) {
            invitation.setStatus(ShareInvitation.InvitationStatus.EXPIRED);
        }
        
        invitationRepository.saveAll(expiredInvitations);
        log.info("Cleaned up {} expired invitations", expiredInvitations.size());
    }

    private String generateInvitationToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
