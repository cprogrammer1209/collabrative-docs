package com.collaborativeeditor.export.controller;

import com.collaborativeeditor.common.dto.ApiResponse;
import com.collaborativeeditor.export.dto.ExportJobDto;
import com.collaborativeeditor.export.dto.ExportRequest;
import com.collaborativeeditor.export.service.ExportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/exports")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @PostMapping
    public ResponseEntity<ApiResponse<ExportJobDto>> createExportJob(@Valid @RequestBody ExportRequest request) {
        Long userId = getCurrentUserId();
        log.info("Creating export job for document {} by user: {}", request.getDocumentId(), userId);
        
        ExportJobDto exportJob = exportService.queueExportJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Export job created successfully", exportJob));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExportJobDto>>> getUserExportJobs() {
        Long userId = getCurrentUserId();
        log.info("Fetching export jobs for user: {}", userId);
        
        List<ExportJobDto> jobs = exportService.getUserExportJobs(userId);
        return ResponseEntity.ok(ApiResponse.success("Export jobs retrieved successfully", jobs));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<ExportJobDto>> getExportJob(@PathVariable Long jobId) {
        Long userId = getCurrentUserId();
        log.info("Fetching export job {} for user: {}", jobId, userId);
        
        ExportJobDto job = exportService.getExportJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("Export job retrieved successfully", job));
    }

    @GetMapping("/document/{documentId}")
    public ResponseEntity<ApiResponse<List<ExportJobDto>>> getDocumentExportJobs(@PathVariable Long documentId) {
        Long userId = getCurrentUserId();
        log.info("Fetching export jobs for document {} by user: {}", documentId, userId);
        
        List<ExportJobDto> jobs = exportService.getDocumentExportJobs(documentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Document export jobs retrieved successfully", jobs));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<ApiResponse<Void>> cancelExportJob(@PathVariable Long jobId) {
        Long userId = getCurrentUserId();
        log.info("Cancelling export job {} by user: {}", jobId, userId);
        
        exportService.cancelExportJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("Export job cancelled successfully", null));
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        log.info("Download request for file: {}", fileName);
        
        try {
            // TODO: Add proper security checks and file validation
            String outputDirectory = "/tmp/exports"; // Should be configurable
            File file = new File(outputDirectory, fileName);
            
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("Error downloading file {}: {}", fileName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // TODO: Extract user ID from JWT token properly
        return 1L; // Placeholder
    }
}
