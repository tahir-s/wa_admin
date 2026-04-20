package com.wa.admin.controller;

import com.wa.admin.dto.RoleDto;
import com.wa.admin.service.PermissionService;
import com.wa.admin.service.RoleService;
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
@RequestMapping("/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @GetMapping
    public String listRoles(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoleDto> rolePage = roleService.findAll(pageable);

        model.addAttribute("roles", rolePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", rolePage.getTotalPages());
        model.addAttribute("totalItems", rolePage.getTotalElements());

        return "role/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("role", new RoleDto());
        model.addAttribute("allPermissions", permissionService.findAll());
        return "role/create";
    }

    @PostMapping("/create")
    public String createRole(@Valid @ModelAttribute("role") RoleDto roleDto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allPermissions", permissionService.findAll());
            return "role/create";
        }

        // Check for duplicate name
        if (roleService.existsByName(roleDto.getName())) {
            result.rejectValue("name", "error.role", "Role name already exists");
            model.addAttribute("allPermissions", permissionService.findAll());
            return "role/create";
        }

        roleService.save(roleDto);
        redirectAttributes.addFlashAttribute("successMessage", "Role created successfully");
        return "redirect:/roles";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        RoleDto role = roleService.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        model.addAttribute("role", role);
        model.addAttribute("allPermissions", permissionService.findAll());
        return "role/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateRole(@PathVariable Long id,
                            @Valid @ModelAttribute("role") RoleDto roleDto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allPermissions", permissionService.findAll());
            return "role/edit";
        }

        // Check for duplicate name (excluding current role)
        if (roleService.existsByName(roleDto.getName()) &&
            !roleService.findById(id).get().getName().equals(roleDto.getName())) {
            result.rejectValue("name", "error.role", "Role name already exists");
            model.addAttribute("allPermissions", permissionService.findAll());
            return "role/edit";
        }

        roleService.update(id, roleDto);
        redirectAttributes.addFlashAttribute("successMessage", "Role updated successfully");
        return "redirect:/roles";
    }

    @PostMapping("/delete/{id}")
    public String deleteRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        roleService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Role deleted successfully");
        return "redirect:/roles";
    }
}