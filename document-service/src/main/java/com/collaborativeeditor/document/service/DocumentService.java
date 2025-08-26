package com.collaborativeeditor.document.service;

import com.collaborativeeditor.common.exception.ResourceNotFoundException;
import com.collaborativeeditor.document.dto.*;
import com.collaborativeeditor.document.entity.Document;
import com.collaborativeeditor.document.entity.DocumentSnapshot;
import com.collaborativeeditor.document.mapper.DocumentMapper;
import com.collaborativeeditor.document.repository.DocumentRepository;
import com.collaborativeeditor.document.repository.DocumentSnapshotRepository;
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
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentSnapshotRepository snapshotRepository;
    private final DocumentMapper documentMapper;

    @Transactional
    public DocumentMetadataDto createDocument(CreateDocumentRequest request, Long userId) {
        log.info("Creating new document for user: {}", userId);
        
        Document document = documentMapper.toEntity(request);
        document.setOwnerId(userId);
        document.setActive(true);
        
        Document savedDocument = documentRepository.save(document);
        
        // Create initial snapshot
        DocumentSnapshot initialSnapshot = DocumentSnapshot.builder()
                .document(savedDocument)
                .content(request.getInitialContent() != null ? request.getInitialContent() : "")
                .contentDelta("{\"ops\":[]}")
                .version("1.0.0")
                .createdBy(userId)
                .isAutoSave(false)
                .build();
        
        snapshotRepository.save(initialSnapshot);
        
        log.info("Document created with ID: {}", savedDocument.getId());
        return documentMapper.toMetadataDto(savedDocument);
    }

    public List<DocumentMetadataDto> getUserDocuments(Long userId) {
        log.info("Fetching documents for user: {}", userId);
        
        List<Document> documents = documentRepository.findUserDocumentsOrderByUpdatedAt(userId);
        return documents.stream()
                .map(documentMapper::toMetadataDto)
                .collect(Collectors.toList());
    }

    public DocumentContentDto getDocument(Long documentId, Long userId) {
        log.info("Fetching document {} for user: {}", documentId, userId);
        
        Document document = documentRepository.findByIdAndActiveTrue(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // TODO: Check permissions here (will be implemented with permission service)
        
        DocumentContentDto contentDto = documentMapper.toContentDto(document);
        
        // Get latest snapshot content
        DocumentSnapshot latestSnapshot = snapshotRepository.findLatestByDocumentId(documentId)
                .orElse(null);
        
        if (latestSnapshot != null) {
            contentDto.setContent(latestSnapshot.getContent());
            contentDto.setContentDelta(latestSnapshot.getContentDelta());
            contentDto.setVersion(latestSnapshot.getVersion());
        }
        
        // Set permissions (placeholder - will be implemented with permission service)
        contentDto.setCanEdit(document.getOwnerId().equals(userId));
        contentDto.setCanView(true);
        
        return contentDto;
    }

    public List<DocumentSnapshotDto> getDocumentHistory(Long documentId, Long userId) {
        log.info("Fetching history for document {} by user: {}", documentId, userId);
        
        Document document = documentRepository.findByIdAndActiveTrue(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // TODO: Check permissions here
        
        List<DocumentSnapshot> snapshots = snapshotRepository.findByDocumentIdOrderByTimestampDesc(documentId);
        return snapshots.stream()
                .map(documentMapper::toSnapshotDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DocumentSnapshotDto saveSnapshot(SaveSnapshotRequest request, Long userId) {
        log.info("Saving snapshot for document {} by user: {}", request.getDocumentId(), userId);
        
        Document document = documentRepository.findByIdAndActiveTrue(request.getDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", request.getDocumentId()));
        
        // TODO: Check edit permissions here
        
        // Generate version if not provided
        String version = request.getVersion();
        if (version == null || version.isEmpty()) {
            Long snapshotCount = snapshotRepository.countByDocumentId(request.getDocumentId());
            version = generateVersion(snapshotCount + 1);
        }
        
        DocumentSnapshot snapshot = DocumentSnapshot.builder()
                .document(document)
                .content(request.getContent())
                .contentDelta(request.getContentDelta())
                .version(version)
                .createdBy(userId)
                .isAutoSave(request.getIsAutoSave())
                .build();
        
        DocumentSnapshot savedSnapshot = snapshotRepository.save(snapshot);
        
        // Update document's updatedAt timestamp
        document.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(document);
        
        log.info("Snapshot saved with ID: {}", savedSnapshot.getId());
        return documentMapper.toSnapshotDto(savedSnapshot);
    }

    @Transactional
    public void deleteDocument(Long documentId, Long userId) {
        log.info("Deleting document {} by user: {}", documentId, userId);
        
        Document document = documentRepository.findByIdAndActiveTrue(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // Check if user is owner
        if (!document.getOwnerId().equals(userId)) {
            throw new IllegalArgumentException("Only document owner can delete the document");
        }
        
        // Soft delete
        document.setActive(false);
        documentRepository.save(document);
        
        log.info("Document {} marked as deleted", documentId);
    }

    public boolean hasAccess(Long documentId, Long userId) {
        Document document = documentRepository.findByIdAndActiveTrue(documentId)
                .orElse(null);
        
        if (document == null) {
            return false;
        }
        
        // TODO: Implement proper permission checking with permission service
        return document.getOwnerId().equals(userId);
    }

    private String generateVersion(Long snapshotNumber) {
        return String.format("1.%d.0", snapshotNumber);
    }
}
