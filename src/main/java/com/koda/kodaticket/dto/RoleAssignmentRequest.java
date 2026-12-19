package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.RoleName;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record RoleAssignmentRequest(
        @NotEmpty(message = "Minimal satu role harus diberikan")
        Set<RoleName> roles
) {
}
