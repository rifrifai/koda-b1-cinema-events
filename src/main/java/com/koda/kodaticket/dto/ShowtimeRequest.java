package com.koda.kodaticket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeRequest(
        @NotNull(message = "movieId wajib diisi")
        Long movieId,

        @NotNull(message = "studioId wajib diisi")
        Long studioId,

        @NotNull(message = "Waktu mulai wajib diisi")
        @Future(message = "Waktu mulai harus di masa depan")
        LocalDateTime startTime,

        @NotNull(message = "Harga wajib diisi")
        @DecimalMin(value = "0.0", message = "Harga tidak boleh negatif")
        BigDecimal price
) {
}
