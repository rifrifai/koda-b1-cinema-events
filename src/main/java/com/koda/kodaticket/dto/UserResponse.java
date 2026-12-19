package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.Role;
import com.koda.kodaticket.entity.User;

import java.util.List;

public record UserResponse(Long id, String username, String email, String fullName, List<String> roles) {

    public static UserResponse from(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .map(Enum::name)
                .sorted()
                .toList();
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), roles);
    }
}
