package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingDetailResponse(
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
        String ownerUsername,
        List<BookingItemResponse> items
) {
    public static BookingDetailResponse of(BookingSummaryResponse s, List<BookingItemResponse> items) {
        return new BookingDetailResponse(s.id(), s.status(), s.showtimeId(), s.movieTitle(), s.cinemaName(),
                s.studioName(), s.startTime(), s.totalAmount(), s.createdAt(), s.expiresAt(),
                s.ownerUsername(), items);
    }
}
