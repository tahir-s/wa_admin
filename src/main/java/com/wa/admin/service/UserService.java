package com.wa.admin.service;

import com.wa.admin.dto.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<UserDto> findAll();

    Page<UserDto> findAll(Pageable pageable);

    Optional<UserDto> findById(Long id);

    Optional<UserDto> findByUsername(String username);

    UserDto save(UserDto userDto);

    UserDto update(Long id, UserDto userDto);

    void deleteById(Long id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsById(Long id);
}