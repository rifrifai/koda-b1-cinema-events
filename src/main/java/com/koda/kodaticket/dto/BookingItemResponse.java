package com.koda.kodaticket.dto;

import java.math.BigDecimal;

public record BookingItemResponse(
        Long id,
        Long showtimeSeatId,
        String rowLabel,
        Integer seatNumber,
        String seatCode,
        BigDecimal price
) {
    // Constructor untuk JPQL constructor expression
    public BookingItemResponse(Long id, Long showtimeSeatId, String rowLabel, Integer seatNumber, BigDecimal price) {
        this(id, showtimeSeatId, rowLabel, seatNumber, rowLabel + seatNumber, price);
    }
}
