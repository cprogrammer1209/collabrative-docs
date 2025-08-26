package com.collaborativeeditor.document.mapper;

import com.collaborativeeditor.document.dto.*;
import com.collaborativeeditor.document.entity.Document;
import com.collaborativeeditor.document.entity.DocumentSnapshot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Document toEntity(CreateDocumentRequest request);
    
    DocumentMetadataDto toMetadataDto(Document document);
    
    @Mapping(target = "documentId", source = "id")
    @Mapping(target = "lastModified", source = "updatedAt")
    @Mapping(target = "content", ignore = true)
    @Mapping(target = "contentDelta", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "canEdit", ignore = true)
    @Mapping(target = "canView", ignore = true)
    DocumentContentDto toContentDto(Document document);
    
    @Mapping(target = "documentId", source = "document.id")
    DocumentSnapshotDto toSnapshotDto(DocumentSnapshot snapshot);
}
