package com.wa.admin.service;

import com.wa.admin.dto.PermissionDto;
import com.wa.admin.entity.Permission;
import com.wa.admin.mapper.PermissionMapper;
import com.wa.admin.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDto> findAll() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PermissionDto> findAll(Pageable pageable) {
        return permissionRepository.findAll(pageable).map(permissionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PermissionDto> findById(Long id) {
        return permissionRepository.findById(id).map(permissionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PermissionDto> findByName(String name) {
        return permissionRepository.findByName(name).map(permissionMapper::toDto);
    }

    @Override
    public PermissionDto save(PermissionDto permissionDto) {
        Permission permission = permissionMapper.toEntity(permissionDto);

        // Set audit fields
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        permission.setCreatedBy(currentUser);
        permission.setUpdatedBy(currentUser);

        Permission savedPermission = permissionRepository.save(permission);
        return permissionMapper.toDto(savedPermission);
    }

    @Override
    public PermissionDto update(Long id, PermissionDto permissionDto) {
        Permission existingPermission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        // Update fields
        existingPermission.setName(permissionDto.getName());
        existingPermission.setDescription(permissionDto.getDescription());

        // Set audit fields
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        existingPermission.setUpdatedBy(currentUser);

        Permission updatedPermission = permissionRepository.save(existingPermission);
        return permissionMapper.toDto(updatedPermission);
    }

    @Override
    public void deleteById(Long id) {
        permissionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return permissionRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return permissionRepository.existsById(id);
    }
}