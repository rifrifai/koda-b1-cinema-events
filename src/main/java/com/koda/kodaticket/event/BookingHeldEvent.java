package com.koda.kodaticket.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Event domain: kursi berhasil di-hold untuk sebuah booking (status PENDING_PAYMENT). */
public record BookingHeldEvent(
        Long bookingId,
        String username,
        String email,
        Long showtimeId,
        int seatCount,
        BigDecimal totalAmount,
        LocalDateTime expiresAt,
        LocalDateTime occurredAt
) {
}
