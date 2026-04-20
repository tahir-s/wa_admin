package com.wa.admin.controller;

import com.wa.admin.dto.PermissionDto;
import com.wa.admin.service.PermissionService;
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
@RequestMapping("/permissions")
@PreAuthorize("hasRole('ADMIN')")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @GetMapping
    public String listPermissions(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PermissionDto> permissionPage = permissionService.findAll(pageable);

        model.addAttribute("permissions", permissionPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", permissionPage.getTotalPages());
        model.addAttribute("totalItems", permissionPage.getTotalElements());

        return "permission/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("permission", new PermissionDto());
        return "permission/create";
    }

    @PostMapping("/create")
    public String createPermission(@Valid @ModelAttribute("permission") PermissionDto permissionDto,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "permission/create";
        }

        // Check for duplicate name
        if (permissionService.existsByName(permissionDto.getName())) {
            result.rejectValue("name", "error.permission", "Permission name already exists");
            return "permission/create";
        }

        permissionService.save(permissionDto);
        redirectAttributes.addFlashAttribute("successMessage", "Permission created successfully");
        return "redirect:/permissions";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        PermissionDto permission = permissionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));
        model.addAttribute("permission", permission);
        return "permission/edit";
    }

    @PostMapping("/edit/{id}")
    public String updatePermission(@PathVariable Long id,
                                  @Valid @ModelAttribute("permission") PermissionDto permissionDto,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "permission/edit";
        }

        // Check for duplicate name (excluding current permission)
        if (permissionService.existsByName(permissionDto.getName()) &&
            !permissionService.findById(id).get().getName().equals(permissionDto.getName())) {
            result.rejectValue("name", "error.permission", "Permission name already exists");
            return "permission/edit";
        }

        permissionService.update(id, permissionDto);
        redirectAttributes.addFlashAttribute("successMessage", "Permission updated successfully");
        return "redirect:/permissions";
    }

    @PostMapping("/delete/{id}")
    public String deletePermission(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        permissionService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Permission deleted successfully");
        return "redirect:/permissions";
    }
}