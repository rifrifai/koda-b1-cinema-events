package com.koda.kodaticket.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username wajib diisi")
        @Size(min = 3, max = 50, message = "Username 3-50 karakter")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Username hanya boleh huruf, angka, titik, garis bawah, dan strip")
        String username,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 150, message = "Email maksimal 150 karakter")
        String email,

        @NotBlank(message = "Password wajib diisi")
        @Size(min = 8, max = 72, message = "Password 8-72 karakter")
        String password,

        @NotBlank(message = "Nama lengkap wajib diisi")
        @Size(max = 100, message = "Nama lengkap maksimal 100 karakter")
        String fullName
) {
}
