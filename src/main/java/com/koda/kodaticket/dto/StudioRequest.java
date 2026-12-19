package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.StudioType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudioRequest(
        @NotBlank(message = "Nama studio wajib diisi")
        @Size(max = 50, message = "Nama studio maksimal 50 karakter")
        String name,

        @NotNull(message = "Tipe studio wajib diisi (REGULAR, PREMIUM, IMAX)")
        StudioType studioType
) {
}
