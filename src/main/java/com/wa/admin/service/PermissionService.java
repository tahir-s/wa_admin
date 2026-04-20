package com.wa.admin.service;

import com.wa.admin.dto.PermissionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PermissionService {

    List<PermissionDto> findAll();

    Page<PermissionDto> findAll(Pageable pageable);

    Optional<PermissionDto> findById(Long id);

    Optional<PermissionDto> findByName(String name);

    PermissionDto save(PermissionDto permissionDto);

    PermissionDto update(Long id, PermissionDto permissionDto);

    void deleteById(Long id);

    boolean existsByName(String name);

    boolean existsById(Long id);
}