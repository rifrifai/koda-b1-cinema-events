package com.koda.kodaticket.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Username atau email wajib diisi")
        String username,

        @NotBlank(message = "Password wajib diisi")
        String password
) {
}
