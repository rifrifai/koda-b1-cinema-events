package com.koda.kodaticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Membuat kursi sekaligus: baris A..(A + rows - 1), masing-masing 1..seatsPerRow.
 */
public record BulkSeatRequest(
        @NotNull(message = "Jumlah baris wajib diisi")
        @Min(value = 1, message = "Jumlah baris minimal 1")
        @Max(value = 26, message = "Jumlah baris maksimal 26 (A-Z)")
        Integer rows,

        @NotNull(message = "Jumlah kursi per baris wajib diisi")
        @Min(value = 1, message = "Kursi per baris minimal 1")
        @Max(value = 100, message = "Kursi per baris maksimal 100")
        Integer seatsPerRow
) {
}
