package com.wa.admin.mapper;

import com.wa.admin.dto.RoleDto;
import com.wa.admin.entity.Role;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RoleMapper {

    public RoleDto toDto(Role role) {
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.setPermissionIds(role.getPermissions().stream().map(permission -> permission.getId()).collect(Collectors.toSet()));
        dto.setPermissionNames(role.getPermissions().stream().map(permission -> permission.getName()).collect(Collectors.toSet()));
        dto.setCreatedBy(role.getCreatedBy());
        dto.setCreatedAt(role.getCreatedAt());
        dto.setUpdatedBy(role.getUpdatedBy());
        dto.setUpdatedAt(role.getUpdatedAt());
        return dto;
    }

    public Role toEntity(RoleDto dto) {
        Role role = new Role();
        role.setId(dto.getId());
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        // Permissions will be set separately
        role.setCreatedBy(dto.getCreatedBy());
        role.setUpdatedBy(dto.getUpdatedBy());
        return role;
    }
}