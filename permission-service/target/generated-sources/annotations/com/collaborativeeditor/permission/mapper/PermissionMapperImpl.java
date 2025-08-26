package com.collaborativeeditor.permission.mapper;

import com.collaborativeeditor.permission.dto.PermissionDto;
import com.collaborativeeditor.permission.dto.ShareInvitationDto;
import com.collaborativeeditor.permission.entity.Permission;
import com.collaborativeeditor.permission.entity.ShareInvitation;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-25T18:13:21+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Ubuntu)"
)
@Component
public class PermissionMapperImpl implements PermissionMapper {

    @Override
    public PermissionDto toDto(Permission permission) {
        if ( permission == null ) {
            return null;
        }

        PermissionDto permissionDto = new PermissionDto();

        permissionDto.setId( permission.getId() );
        permissionDto.setDocumentId( permission.getDocumentId() );
        permissionDto.setUserId( permission.getUserId() );
        permissionDto.setRole( permission.getRole() );
        permissionDto.setGrantedBy( permission.getGrantedBy() );
        permissionDto.setActive( permission.getActive() );
        permissionDto.setCreatedAt( permission.getCreatedAt() );
        permissionDto.setUpdatedAt( permission.getUpdatedAt() );

        return permissionDto;
    }

    @Override
    public ShareInvitationDto toDto(ShareInvitation invitation) {
        if ( invitation == null ) {
            return null;
        }

        ShareInvitationDto shareInvitationDto = new ShareInvitationDto();

        shareInvitationDto.setId( invitation.getId() );
        shareInvitationDto.setDocumentId( invitation.getDocumentId() );
        shareInvitationDto.setInvitedEmail( invitation.getInvitedEmail() );
        shareInvitationDto.setInvitedBy( invitation.getInvitedBy() );
        shareInvitationDto.setRole( invitation.getRole() );
        shareInvitationDto.setInvitationToken( invitation.getInvitationToken() );
        shareInvitationDto.setStatus( invitation.getStatus() );
        shareInvitationDto.setExpiresAt( invitation.getExpiresAt() );
        shareInvitationDto.setAcceptedAt( invitation.getAcceptedAt() );
        shareInvitationDto.setCreatedAt( invitation.getCreatedAt() );

        return shareInvitationDto;
    }
}
