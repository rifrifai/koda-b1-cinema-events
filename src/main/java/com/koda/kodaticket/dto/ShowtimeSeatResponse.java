package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.SeatStatus;

public record ShowtimeSeatResponse(
        Long id,
        Long seatId,
        String rowLabel,
        Integer seatNumber,
        String seatCode,
        SeatStatus status
) {
    // Constructor untuk JPQL constructor expression
    public ShowtimeSeatResponse(Long id, Long seatId, String rowLabel, Integer seatNumber, SeatStatus status) {
        this(id, seatId, rowLabel, seatNumber, rowLabel + seatNumber, status);
    }
}
