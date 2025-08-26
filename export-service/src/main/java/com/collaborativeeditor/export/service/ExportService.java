package com.collaborativeeditor.export.service;

import com.collaborativeeditor.common.exception.ResourceNotFoundException;
import com.collaborativeeditor.export.config.RabbitMQConfig;
import com.collaborativeeditor.export.dto.ExportJobDto;
import com.collaborativeeditor.export.dto.ExportJobMessage;
import com.collaborativeeditor.export.dto.ExportRequest;
import com.collaborativeeditor.export.entity.ExportJob;
import com.collaborativeeditor.export.mapper.ExportJobMapper;
import com.collaborativeeditor.export.repository.ExportJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final ExportJobRepository exportJobRepository;
    private final ExportJobMapper exportJobMapper;
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${export.max-pending-jobs-per-user:5}")
    private int maxPendingJobsPerUser;

    @Transactional
    public ExportJobDto queueExportJob(ExportRequest request, Long userId) {
        log.info("Queuing export job for document {} in format {} by user: {}", 
                request.getDocumentId(), request.getFormat(), userId);
        
        // Check user's pending job limit
        Long pendingJobs = exportJobRepository.countPendingJobsByUser(userId);
        if (pendingJobs >= maxPendingJobsPerUser) {
            throw new IllegalArgumentException("Too many pending export jobs. Maximum allowed: " + maxPendingJobsPerUser);
        }
        
        // TODO: Fetch document details and validate permissions
        String documentTitle = "Document " + request.getDocumentId(); // Placeholder
        String documentContent = "Sample content"; // Placeholder - should fetch from document service
        
        // Create export job
        ExportJob exportJob = ExportJob.builder()
                .documentId(request.getDocumentId())
                .documentTitle(documentTitle)
                .requestedBy(userId)
                .format(request.getFormat())
                .status(ExportJob.JobStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7)) // Files expire after 7 days
                .build();
        
        ExportJob savedJob = exportJobRepository.save(exportJob);
        
        // Create message for queue
        ExportJobMessage message = new ExportJobMessage();
        message.setJobId(savedJob.getId());
        message.setDocumentId(request.getDocumentId());
        message.setDocumentTitle(documentTitle);
        message.setRequestedBy(userId);
        message.setFormat(request.getFormat());
        message.setDocumentContent(documentContent);
        message.setOptions(request.getOptions());
        
        // Send to RabbitMQ queue
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXPORT_EXCHANGE,
                RabbitMQConfig.EXPORT_ROUTING_KEY,
                message
        );
        
        log.info("Export job {} queued successfully", savedJob.getId());
        return exportJobMapper.toDto(savedJob);
    }

    public List<ExportJobDto> getUserExportJobs(Long userId) {
        log.info("Fetching export jobs for user: {}", userId);
        
        List<ExportJob> jobs = exportJobRepository.findByRequestedByOrderByCreatedAtDesc(userId);
        return jobs.stream()
                .map(exportJobMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<ExportJobDto> getDocumentExportJobs(Long documentId, Long userId) {
        log.info("Fetching export jobs for document {} by user: {}", documentId, userId);
        
        // TODO: Check if user has permission to view document export jobs
        
        List<ExportJob> jobs = exportJobRepository.findByDocumentIdOrderByCreatedAtDesc(documentId);
        return jobs.stream()
                .map(exportJobMapper::toDto)
                .collect(Collectors.toList());
    }

    public ExportJobDto getExportJob(Long jobId, Long userId) {
        log.info("Fetching export job {} for user: {}", jobId, userId);
        
        ExportJob job = exportJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Export job", "id", jobId));
        
        // Check if user owns the job or has permission to view it
        if (!job.getRequestedBy().equals(userId)) {
            // TODO: Check if user has permission to view document
            throw new IllegalArgumentException("You don't have permission to view this export job");
        }
        
        return exportJobMapper.toDto(job);
    }

    @Transactional
    public void updateJobStatus(Long jobId, ExportJob.JobStatus status, String errorMessage) {
        log.info("Updating export job {} status to: {}", jobId, status);
        
        ExportJob job = exportJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Export job", "id", jobId));
        
        job.setStatus(status);
        if (errorMessage != null) {
            job.setErrorMessage(errorMessage);
        }
        
        if (status == ExportJob.JobStatus.PROCESSING) {
            job.setStartedAt(LocalDateTime.now());
        } else if (status == ExportJob.JobStatus.COMPLETED || status == ExportJob.JobStatus.FAILED) {
            job.setCompletedAt(LocalDateTime.now());
        }
        
        exportJobRepository.save(job);
        log.info("Export job {} status updated to: {}", jobId, status);
    }

    @Transactional
    public void updateJobResult(Long jobId, String filePath, Long fileSize, String downloadUrl) {
        log.info("Updating export job {} with result file: {}", jobId, filePath);
        
        ExportJob job = exportJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Export job", "id", jobId));
        
        job.setFilePath(filePath);
        job.setFileSize(fileSize);
        job.setDownloadUrl(downloadUrl);
        job.setStatus(ExportJob.JobStatus.COMPLETED);
        job.setCompletedAt(LocalDateTime.now());
        
        exportJobRepository.save(job);
        log.info("Export job {} completed with file: {}", jobId, filePath);
    }

    @Transactional
    public void cancelExportJob(Long jobId, Long userId) {
        log.info("Cancelling export job {} by user: {}", jobId, userId);
        
        ExportJob job = exportJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Export job", "id", jobId));
        
        // Check if user owns the job
        if (!job.getRequestedBy().equals(userId)) {
            throw new IllegalArgumentException("You can only cancel your own export jobs");
        }
        
        // Can only cancel pending or processing jobs
        if (job.getStatus() != ExportJob.JobStatus.PENDING && 
            job.getStatus() != ExportJob.JobStatus.PROCESSING) {
            throw new IllegalArgumentException("Cannot cancel job with status: " + job.getStatus());
        }
        
        job.setStatus(ExportJob.JobStatus.FAILED);
        job.setErrorMessage("Cancelled by user");
        job.setCompletedAt(LocalDateTime.now());
        
        exportJobRepository.save(job);
        log.info("Export job {} cancelled", jobId);
    }

    @Transactional
    public void cleanupExpiredJobs() {
        log.info("Cleaning up expired export jobs");
        
        List<ExportJob> expiredJobs = exportJobRepository.findExpiredJobs(LocalDateTime.now());
        
        for (ExportJob job : expiredJobs) {
            job.setStatus(ExportJob.JobStatus.EXPIRED);
            // TODO: Delete actual files from storage
            log.debug("Marking job {} as expired", job.getId());
        }
        
        exportJobRepository.saveAll(expiredJobs);
        log.info("Cleaned up {} expired export jobs", expiredJobs.size());
    }
}
