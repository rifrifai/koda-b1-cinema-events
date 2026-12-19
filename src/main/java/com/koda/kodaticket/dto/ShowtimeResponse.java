package com.koda.kodaticket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO Projection untuk Showtime. Dipakai sebagai target constructor expression JPQL,
 * sehingga movie, studio, dan cinema diambil dalam SATU query (tanpa N+1).
 */
public record ShowtimeResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long cinemaId,
        String cinemaName,
        Long studioId,
        String studioName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price
) {
}
