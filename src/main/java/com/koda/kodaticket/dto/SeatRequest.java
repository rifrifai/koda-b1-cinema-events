package com.koda.kodaticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SeatRequest(
        @NotBlank(message = "Baris kursi wajib diisi")
        @Pattern(regexp = "^[A-Za-z]{1,3}$", message = "Baris kursi harus 1-3 huruf, contoh: A")
        String rowLabel,

        @NotNull(message = "Nomor kursi wajib diisi")
        @Min(value = 1, message = "Nomor kursi minimal 1")
        @Max(value = 100, message = "Nomor kursi maksimal 100")
        Integer seatNumber
) {
}
