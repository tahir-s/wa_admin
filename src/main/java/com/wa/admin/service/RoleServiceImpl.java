package com.wa.admin.service;

import com.wa.admin.dto.RoleDto;
import com.wa.admin.entity.Permission;
import com.wa.admin.entity.Role;
import com.wa.admin.mapper.RoleMapper;
import com.wa.admin.repository.PermissionRepository;
import com.wa.admin.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoleDto> findAll() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleDto> findAll(Pageable pageable) {
        return roleRepository.findAll(pageable).map(roleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoleDto> findById(Long id) {
        return roleRepository.findById(id).map(roleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoleDto> findByName(String name) {
        return roleRepository.findByName(name).map(roleMapper::toDto);
    }

    @Override
    public RoleDto save(RoleDto roleDto) {
        Role role = roleMapper.toEntity(roleDto);

        // Set permissions
        if (roleDto.getPermissionIds() != null && !roleDto.getPermissionIds().isEmpty()) {
            Set<Permission> permissions = roleDto.getPermissionIds().stream()
                    .map(permId -> permissionRepository.findById(permId).orElse(null))
                    .filter(perm -> perm != null)
                    .collect(Collectors.toSet());
            role.setPermissions(permissions);
        }

        // Set audit fields
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        role.setCreatedBy(currentUser);
        role.setUpdatedBy(currentUser);

        Role savedRole = roleRepository.save(role);
        return roleMapper.toDto(savedRole);
    }

    @Override
    public RoleDto update(Long id, RoleDto roleDto) {
        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        // Update fields
        existingRole.setName(roleDto.getName());
        existingRole.setDescription(roleDto.getDescription());

        // Update permissions
        if (roleDto.getPermissionIds() != null) {
            Set<Permission> permissions = roleDto.getPermissionIds().stream()
                    .map(permId -> permissionRepository.findById(permId).orElse(null))
                    .filter(perm -> perm != null)
                    .collect(Collectors.toSet());
            existingRole.setPermissions(permissions);
        }

        // Set audit fields
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        existingRole.setUpdatedBy(currentUser);

        Role updatedRole = roleRepository.save(existingRole);
        return roleMapper.toDto(updatedRole);
    }

    @Override
    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return roleRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return roleRepository.existsById(id);
    }
}