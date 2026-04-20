package com.wa.admin.mapper;

import com.wa.admin.dto.PermissionDto;
import com.wa.admin.entity.Permission;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public PermissionDto toDto(Permission permission) {
        PermissionDto dto = new PermissionDto();
        dto.setId(permission.getId());
        dto.setName(permission.getName());
        dto.setDescription(permission.getDescription());
        dto.setCreatedBy(permission.getCreatedBy());
        dto.setCreatedAt(permission.getCreatedAt());
        dto.setUpdatedBy(permission.getUpdatedBy());
        dto.setUpdatedAt(permission.getUpdatedAt());
        return dto;
    }

    public Permission toEntity(PermissionDto dto) {
        Permission permission = new Permission();
        permission.setId(dto.getId());
        permission.setName(dto.getName());
        permission.setDescription(dto.getDescription());
        permission.setCreatedBy(dto.getCreatedBy());
        permission.setUpdatedBy(dto.getUpdatedBy());
        return permission;
    }
}