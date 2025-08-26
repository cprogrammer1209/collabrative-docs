package com.collaborativeeditor.permission.mapper;

import com.collaborativeeditor.permission.dto.PermissionDto;
import com.collaborativeeditor.permission.dto.ShareInvitationDto;
import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.entity.ShareInvitation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    
    @Mapping(target = "userEmail", ignore = true)
    @Mapping(target = "userName", ignore = true)
    @Mapping(target = "grantedByName", ignore = true)
    PermissionDto toDto(Permission permission);
    
    @Mapping(target = "documentTitle", ignore = true)
    @Mapping(target = "invitedByName", ignore = true)
    ShareInvitationDto toDto(ShareInvitation invitation);
}
