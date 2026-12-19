package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO Projection untuk daftar booking (dibentuk langsung oleh JPQL). */
public record BookingSummaryResponse(
        Long id,
        BookingStatus status,
        Long showtimeId,
        String movieTitle,
        String cinemaName,
        String studioName,
        LocalDateTime startTime,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        String ownerUsername
) {
}
