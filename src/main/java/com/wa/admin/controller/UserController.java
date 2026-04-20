package com.wa.admin.controller;

import com.wa.admin.dto.UserDto;
import com.wa.admin.service.RoleService;
import com.wa.admin.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @GetMapping
    public String listUsers(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> userPage = userService.findAll(pageable);

        model.addAttribute("users", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("totalItems", userPage.getTotalElements());

        return "user/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new UserDto());
        model.addAttribute("allRoles", roleService.findAll());
        return "user/create";
    }

    @PostMapping("/create")
    public String createUser(@Valid @ModelAttribute("user") UserDto userDto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allRoles", roleService.findAll());
            return "user/create";
        }

        // Check for duplicate username
        if (userService.existsByUsername(userDto.getUsername())) {
            result.rejectValue("username", "error.user", "Username already exists");
            model.addAttribute("allRoles", roleService.findAll());
            return "user/create";
        }

        // Check for duplicate email
        if (userService.existsByEmail(userDto.getEmail())) {
            result.rejectValue("email", "error.user", "Email already exists");
            model.addAttribute("allRoles", roleService.findAll());
            return "user/create";
        }

        userService.save(userDto);
        redirectAttributes.addFlashAttribute("successMessage", "User created successfully");
        return "redirect:/users";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        UserDto user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.findAll());
        return "user/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateUser(@PathVariable Long id,
                            @Valid @ModelAttribute("user") UserDto userDto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allRoles", roleService.findAll());
            return "user/edit";
        }

        // Check for duplicate username (excluding current user)
        if (userService.existsByUsername(userDto.getUsername()) &&
            !userService.findById(id).get().getUsername().equals(userDto.getUsername())) {
            result.rejectValue("username", "error.user", "Username already exists");
            model.addAttribute("allRoles", roleService.findAll());
            return "user/edit";
        }

        // Check for duplicate email (excluding current user)
        if (userService.existsByEmail(userDto.getEmail()) &&
            !userService.findById(id).get().getEmail().equals(userDto.getEmail())) {
            result.rejectValue("email", "error.user", "Email already exists");
            model.addAttribute("allRoles", roleService.findAll());
            return "user/edit";
        }

        userService.update(id, userDto);
        redirectAttributes.addFlashAttribute("successMessage", "User updated successfully");
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully");
        return "redirect:/users";
    }
}