package com.collaborativeeditor.export.listener;

import com.collaborativeeditor.export.config.RabbitMQConfig;
import com.collaborativeeditor.export.dto.ExportJobMessage;
import com.collaborativeeditor.export.dto.ExportNotification;
import com.collaborativeeditor.export.entity.ExportJob;
import com.collaborativeeditor.export.service.DocumentExportProcessor;
import com.collaborativeeditor.export.service.ExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExportJobListener {

    private final ExportService exportService;
    private final DocumentExportProcessor exportProcessor;
    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = RabbitMQConfig.EXPORT_QUEUE)
    public void handleExportJob(ExportJobMessage message) {
        log.info("Processing export job: {} for document: {}", message.getJobId(), message.getDocumentId());
        
        try {
            // Update job status to processing
            exportService.updateJobStatus(message.getJobId(), ExportJob.JobStatus.PROCESSING, null);
            
            // Send real-time notification that processing started
            sendRealtimeNotification(message.getRequestedBy(), message.getJobId(), 
                    ExportJob.JobStatus.PROCESSING, null, null);
            
            // Process the export
            DocumentExportProcessor.ExportResult result = exportProcessor.processExport(
                    message.getJobId(),
                    message.getDocumentTitle(),
                    message.getDocumentContent(),
                    message.getFormat()
            );
            
            if (result.isSuccess()) {
                // Update job with success result
                exportService.updateJobResult(
                        message.getJobId(),
                        result.getFilePath(),
                        result.getFileSize(),
                        result.getDownloadUrl()
                );
                
                // Send success notification
                ExportNotification notification = new ExportNotification(
                        message.getJobId(),
                        message.getRequestedBy(),
                        message.getDocumentId(),
                        message.getDocumentTitle(),
                        message.getFormat(),
                        ExportJob.JobStatus.COMPLETED,
                        result.getDownloadUrl(),
                        null
                );
                
                sendNotification(notification);
                sendRealtimeNotification(message.getRequestedBy(), message.getJobId(), 
                        ExportJob.JobStatus.COMPLETED, result.getDownloadUrl(), null);
                
                log.info("Export job {} completed successfully", message.getJobId());
                
            } else {
                // Update job with failure
                exportService.updateJobStatus(message.getJobId(), ExportJob.JobStatus.FAILED, result.getErrorMessage());
                
                // Send failure notification
                ExportNotification notification = new ExportNotification(
                        message.getJobId(),
                        message.getRequestedBy(),
                        message.getDocumentId(),
                        message.getDocumentTitle(),
                        message.getFormat(),
                        ExportJob.JobStatus.FAILED,
                        null,
                        result.getErrorMessage()
                );
                
                sendNotification(notification);
                sendRealtimeNotification(message.getRequestedBy(), message.getJobId(), 
                        ExportJob.JobStatus.FAILED, null, result.getErrorMessage());
                
                log.error("Export job {} failed: {}", message.getJobId(), result.getErrorMessage());
            }
            
        } catch (Exception e) {
            log.error("Error processing export job {}: {}", message.getJobId(), e.getMessage(), e);
            
            // Update job status to failed
            exportService.updateJobStatus(message.getJobId(), ExportJob.JobStatus.FAILED, e.getMessage());
            
            // Send failure notification
            ExportNotification notification = new ExportNotification(
                    message.getJobId(),
                    message.getRequestedBy(),
                    message.getDocumentId(),
                    message.getDocumentTitle(),
                    message.getFormat(),
                    ExportJob.JobStatus.FAILED,
                    null,
                    e.getMessage()
            );
            
            sendNotification(notification);
            sendRealtimeNotification(message.getRequestedBy(), message.getJobId(), 
                    ExportJob.JobStatus.FAILED, null, e.getMessage());
        }
    }

    private void sendNotification(ExportNotification notification) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.NOTIFICATION_EXCHANGE,
                    RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                    notification
            );
            log.debug("Sent notification for export job: {}", notification.getJobId());
        } catch (Exception e) {
            log.error("Failed to send notification for export job {}: {}", 
                    notification.getJobId(), e.getMessage());
        }
    }

    private void sendRealtimeNotification(Long userId, Long jobId, ExportJob.JobStatus status, 
                                        String downloadUrl, String errorMessage) {
        try {
            ExportNotification realtimeNotification = new ExportNotification();
            realtimeNotification.setJobId(jobId);
            realtimeNotification.setUserId(userId);
            realtimeNotification.setStatus(status);
            realtimeNotification.setDownloadUrl(downloadUrl);
            realtimeNotification.setErrorMessage(errorMessage);
            
            // Send to user-specific WebSocket topic
            String destination = "/user/" + userId + "/queue/export-notifications";
            messagingTemplate.convertAndSend(destination, realtimeNotification);
            
            log.debug("Sent real-time notification to user {} for export job: {}", userId, jobId);
        } catch (Exception e) {
            log.error("Failed to send real-time notification for export job {}: {}", 
                    jobId, e.getMessage());
        }
    }
}
