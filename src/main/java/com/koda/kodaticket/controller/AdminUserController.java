package com.koda.kodaticket.controller;

import com.koda.kodaticket.dto.RoleAssignmentRequest;
import com.koda.kodaticket.dto.UserResponse;
import com.koda.kodaticket.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint untuk SUPER_ADMIN (dibatasi di SecurityConfig). */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserAdminService userAdminService;

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @PutMapping("/{id}/roles")
    public UserResponse assignRoles(@PathVariable Long id, @Valid @RequestBody RoleAssignmentRequest request) {
        return userAdminService.assignRoles(id, request);
    }
}
