package com.collaborativeeditor.document.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_snapshots", indexes = {
    @Index(name = "idx_snapshot_document", columnList = "document_id"),
    @Index(name = "idx_snapshot_timestamp", columnList = "timestamp")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentSnapshot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "content_delta", columnDefinition = "JSONB")
    private String contentDelta;
    
    @Column(length = 100)
    private String version;
    
    @Column(name = "created_by")
    private Long createdBy;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;
    
    @Builder.Default
    @Column(nullable = false)
    private Boolean isAutoSave = false;
}
