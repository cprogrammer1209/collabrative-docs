package com.collaborativeeditor.document.mapper;

import com.collaborativeeditor.document.dto.CreateDocumentRequest;
import com.collaborativeeditor.document.dto.DocumentContentDto;
import com.collaborativeeditor.document.dto.DocumentMetadataDto;
import com.collaborativeeditor.document.dto.DocumentSnapshotDto;
import com.collaborativeeditor.document.entity.Document;
import com.collaborativeeditor.document.entity.DocumentSnapshot;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-25T18:13:16+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Ubuntu)"
)
@Component
public class DocumentMapperImpl implements DocumentMapper {

    @Override
    public Document toEntity(CreateDocumentRequest request) {
        if ( request == null ) {
            return null;
        }

        Document.DocumentBuilder document = Document.builder();

        document.title( request.getTitle() );
        document.description( request.getDescription() );

        return document.build();
    }

    @Override
    public DocumentMetadataDto toMetadataDto(Document document) {
        if ( document == null ) {
            return null;
        }

        DocumentMetadataDto documentMetadataDto = new DocumentMetadataDto();

        documentMetadataDto.setId( document.getId() );
        documentMetadataDto.setTitle( document.getTitle() );
        documentMetadataDto.setDescription( document.getDescription() );
        documentMetadataDto.setOwnerId( document.getOwnerId() );
        documentMetadataDto.setActive( document.getActive() );
        documentMetadataDto.setCreatedAt( document.getCreatedAt() );
        documentMetadataDto.setUpdatedAt( document.getUpdatedAt() );

        return documentMetadataDto;
    }

    @Override
    public DocumentContentDto toContentDto(Document document) {
        if ( document == null ) {
            return null;
        }

        DocumentContentDto documentContentDto = new DocumentContentDto();

        documentContentDto.setDocumentId( document.getId() );
        documentContentDto.setLastModified( document.getUpdatedAt() );
        documentContentDto.setTitle( document.getTitle() );
        documentContentDto.setOwnerId( document.getOwnerId() );

        return documentContentDto;
    }

    @Override
    public DocumentSnapshotDto toSnapshotDto(DocumentSnapshot snapshot) {
        if ( snapshot == null ) {
            return null;
        }

        DocumentSnapshotDto documentSnapshotDto = new DocumentSnapshotDto();

        documentSnapshotDto.setDocumentId( snapshotDocumentId( snapshot ) );
        documentSnapshotDto.setId( snapshot.getId() );
        documentSnapshotDto.setContent( snapshot.getContent() );
        documentSnapshotDto.setContentDelta( snapshot.getContentDelta() );
        documentSnapshotDto.setVersion( snapshot.getVersion() );
        documentSnapshotDto.setCreatedBy( snapshot.getCreatedBy() );
        documentSnapshotDto.setTimestamp( snapshot.getTimestamp() );
        documentSnapshotDto.setIsAutoSave( snapshot.getIsAutoSave() );

        return documentSnapshotDto;
    }

    private Long snapshotDocumentId(DocumentSnapshot documentSnapshot) {
        if ( documentSnapshot == null ) {
            return null;
        }
        Document document = documentSnapshot.getDocument();
        if ( document == null ) {
            return null;
        }
        Long id = document.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
