package com.koda.kodaticket.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * showtimeSeatIds adalah "id" pada GET /api/showtimes/{id}/seats (bukan id kursi fisik).
 */
public record BookingRequest(
        @NotNull(message = "showtimeId wajib diisi")
        Long showtimeId,

        @NotEmpty(message = "Pilih minimal satu kursi")
        List<@NotNull(message = "id kursi tidak boleh kosong") Long> showtimeSeatIds
) {
}
