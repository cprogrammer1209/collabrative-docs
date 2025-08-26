package com.collaborativeeditor.export.service;

import com.collaborativeeditor.export.entity.ExportJob;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class DocumentExportProcessor {

    @Value("${export.output-directory:/tmp/exports}")
    private String outputDirectory;

    @Value("${export.base-url:http://localhost:8080/api/exports}")
    private String baseUrl;

    public ExportResult processExport(Long jobId, String documentTitle, String content, ExportJob.ExportFormat format) {
        log.info("Processing export job {} in format: {}", jobId, format);
        
        try {
            // Ensure output directory exists
            Path outputPath = Paths.get(outputDirectory);
            Files.createDirectories(outputPath);
            
            String fileName = generateFileName(documentTitle, format);
            Path filePath = outputPath.resolve(fileName);
            
            switch (format) {
                case PDF -> exportToPdf(content, filePath, documentTitle);
                case DOCX -> exportToDocx(content, filePath, documentTitle);
                case TXT -> exportToTxt(content, filePath);
                case HTML -> exportToHtml(content, filePath, documentTitle);
                default -> throw new IllegalArgumentException("Unsupported export format: " + format);
            }
            
            long fileSize = Files.size(filePath);
            String downloadUrl = generateDownloadUrl(fileName);
            
            log.info("Export job {} completed successfully. File: {}, Size: {} bytes", 
                    jobId, fileName, fileSize);
            
            return new ExportResult(filePath.toString(), fileSize, downloadUrl, null);
            
        } catch (Exception e) {
            log.error("Error processing export job {}: {}", jobId, e.getMessage(), e);
            return new ExportResult(null, 0L, null, e.getMessage());
        }
    }

    private void exportToPdf(String content, Path filePath, String title) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath.toFile()));
        
        document.open();
        
        // Add title
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Paragraph titleParagraph = new Paragraph(title, titleFont);
        titleParagraph.setAlignment(Element.ALIGN_CENTER);
        titleParagraph.setSpacingAfter(20);
        document.add(titleParagraph);
        
        // Add content
        Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        
        // Split content by lines and add paragraphs
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                Paragraph paragraph = new Paragraph(line, contentFont);
                paragraph.setSpacingAfter(10);
                document.add(paragraph);
            } else {
                document.add(new Paragraph(" "));
            }
        }
        
        document.close();
    }

    private void exportToDocx(String content, Path filePath, String title) throws IOException {
        XWPFDocument document = new XWPFDocument();
        
        // Add title
        XWPFParagraph titleParagraph = document.createParagraph();
        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(18);
        titleParagraph.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
        
        // Add empty line
        document.createParagraph();
        
        // Add content
        String[] lines = content.split("\n");
        for (String line : lines) {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText(line);
            run.setFontSize(12);
        }
        
        try (FileOutputStream out = new FileOutputStream(filePath.toFile())) {
            document.write(out);
        }
        
        document.close();
    }

    private void exportToTxt(String content, Path filePath) throws IOException {
        Files.write(filePath, content.getBytes());
    }

    private void exportToHtml(String content, Path filePath, String title) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<title>").append(escapeHtml(title)).append("</title>\n");
        html.append("<style>\n");
        html.append("body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }\n");
        html.append("h1 { color: #333; text-align: center; }\n");
        html.append("p { margin-bottom: 10px; }\n");
        html.append("</style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("<h1>").append(escapeHtml(title)).append("</h1>\n");
        
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                html.append("<p>").append(escapeHtml(line)).append("</p>\n");
            } else {
                html.append("<br>\n");
            }
        }
        
        html.append("</body>\n");
        html.append("</html>");
        
        Files.write(filePath, html.toString().getBytes());
    }

    private String generateFileName(String documentTitle, ExportJob.ExportFormat format) {
        String sanitizedTitle = documentTitle.replaceAll("[^a-zA-Z0-9\\-_]", "_");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String extension = format.name().toLowerCase();
        return String.format("%s_%s.%s", sanitizedTitle, timestamp, extension);
    }

    private String generateDownloadUrl(String fileName) {
        return String.format("%s/download/%s", baseUrl, fileName);
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }

    public static class ExportResult {
        private final String filePath;
        private final Long fileSize;
        private final String downloadUrl;
        private final String errorMessage;

        public ExportResult(String filePath, Long fileSize, String downloadUrl, String errorMessage) {
            this.filePath = filePath;
            this.fileSize = fileSize;
            this.downloadUrl = downloadUrl;
            this.errorMessage = errorMessage;
        }

        public String getFilePath() { return filePath; }
        public Long getFileSize() { return fileSize; }
        public String getDownloadUrl() { return downloadUrl; }
        public String getErrorMessage() { return errorMessage; }
        public boolean isSuccess() { return errorMessage == null; }
    }
}
