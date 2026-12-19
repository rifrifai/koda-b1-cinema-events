package com.koda.kodaticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaRequest(
        @NotBlank(message = "Nama cinema wajib diisi")
        @Size(max = 100, message = "Nama cinema maksimal 100 karakter")
        String name,

        @NotBlank(message = "Kota wajib diisi")
        @Size(max = 100, message = "Kota maksimal 100 karakter")
        String city,

        @NotBlank(message = "Alamat wajib diisi")
        @Size(max = 255, message = "Alamat maksimal 255 karakter")
        String address
) {
}
