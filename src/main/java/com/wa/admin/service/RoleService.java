package com.wa.admin.service;

import com.wa.admin.dto.RoleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface RoleService {

    List<RoleDto> findAll();

    Page<RoleDto> findAll(Pageable pageable);

    Optional<RoleDto> findById(Long id);

    Optional<RoleDto> findByName(String name);

    RoleDto save(RoleDto roleDto);

    RoleDto update(Long id, RoleDto roleDto);

    void deleteById(Long id);

    boolean existsByName(String name);

    boolean existsById(Long id);
}