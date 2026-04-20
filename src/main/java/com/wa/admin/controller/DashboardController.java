package com.wa.admin.controller;

import com.wa.admin.service.PermissionService;
import com.wa.admin.service.RoleService;
import com.wa.admin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Add statistics
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("totalRoles", roleService.findAll().size());
        model.addAttribute("totalPermissions", permissionService.findAll().size());

        return "dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}