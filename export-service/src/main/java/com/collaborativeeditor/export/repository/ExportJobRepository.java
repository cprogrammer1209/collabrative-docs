package com.collaborativeeditor.export.repository;

import com.collaborativeeditor.export.entity.ExportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExportJobRepository extends JpaRepository<ExportJob, Long> {
    
    List<ExportJob> findByRequestedByOrderByCreatedAtDesc(Long requestedBy);
    
    List<ExportJob> findByDocumentIdOrderByCreatedAtDesc(Long documentId);
    
    List<ExportJob> findByStatus(ExportJob.JobStatus status);
    
    @Query("SELECT ej FROM ExportJob ej WHERE ej.status = 'COMPLETED' AND ej.expiresAt < :now")
    List<ExportJob> findExpiredJobs(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(ej) FROM ExportJob ej WHERE ej.requestedBy = :userId AND ej.status = 'PENDING'")
    Long countPendingJobsByUser(@Param("userId") Long userId);
    
    @Query("SELECT ej FROM ExportJob ej WHERE ej.requestedBy = :userId AND ej.status IN ('PENDING', 'PROCESSING')")
    List<ExportJob> findActiveJobsByUser(@Param("userId") Long userId);
}
