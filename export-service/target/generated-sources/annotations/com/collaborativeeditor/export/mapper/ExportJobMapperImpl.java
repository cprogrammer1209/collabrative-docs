package com.collaborativeeditor.export.mapper;

import com.collaborativeeditor.export.dto.ExportJobDto;
import com.collaborativeeditor.export.entity.ExportJob;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-25T18:13:25+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Ubuntu)"
)
@Component
public class ExportJobMapperImpl implements ExportJobMapper {

    @Override
    public ExportJobDto toDto(ExportJob exportJob) {
        if ( exportJob == null ) {
            return null;
        }

        ExportJobDto exportJobDto = new ExportJobDto();

        exportJobDto.setId( exportJob.getId() );
        exportJobDto.setDocumentId( exportJob.getDocumentId() );
        exportJobDto.setDocumentTitle( exportJob.getDocumentTitle() );
        exportJobDto.setRequestedBy( exportJob.getRequestedBy() );
        exportJobDto.setFormat( exportJob.getFormat() );
        exportJobDto.setStatus( exportJob.getStatus() );
        exportJobDto.setFilePath( exportJob.getFilePath() );
        exportJobDto.setFileSize( exportJob.getFileSize() );
        exportJobDto.setDownloadUrl( exportJob.getDownloadUrl() );
        exportJobDto.setErrorMessage( exportJob.getErrorMessage() );
        exportJobDto.setStartedAt( exportJob.getStartedAt() );
        exportJobDto.setCompletedAt( exportJob.getCompletedAt() );
        exportJobDto.setExpiresAt( exportJob.getExpiresAt() );
        exportJobDto.setCreatedAt( exportJob.getCreatedAt() );
        exportJobDto.setUpdatedAt( exportJob.getUpdatedAt() );

        return exportJobDto;
    }
}
