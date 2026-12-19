package com.koda.kodaticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieRequest(
        @NotBlank(message = "Judul film wajib diisi")
        @Size(max = 150, message = "Judul film maksimal 150 karakter")
        String title,

        @NotNull(message = "Durasi film wajib diisi")
        @Min(value = 1, message = "Durasi minimal 1 menit")
        @Max(value = 600, message = "Durasi maksimal 600 menit")
        Integer durationMinutes,

        @Size(max = 50, message = "Genre maksimal 50 karakter")
        String genre,

        @Size(max = 10, message = "Rating usia maksimal 10 karakter")
        String ageRating,

        Boolean active
) {
}
