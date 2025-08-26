package com.collaborativeeditor.export.mapper;

import com.collaborativeeditor.export.dto.ExportJobDto;
import com.collaborativeeditor.export.entity.ExportJob;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExportJobMapper {
    
    @Mapping(target = "requestedByName", ignore = true)
    ExportJobDto toDto(ExportJob exportJob);
}
