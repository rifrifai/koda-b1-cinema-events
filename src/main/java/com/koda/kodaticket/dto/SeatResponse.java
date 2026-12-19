package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.Seat;

public record SeatResponse(Long id, Long studioId, String rowLabel, Integer seatNumber, String seatCode) {

    // studioId dikirim eksplisit supaya tidak memicu lazy loading Studio
    public static SeatResponse from(Seat seat, Long studioId) {
        return new SeatResponse(
                seat.getId(),
                studioId,
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getRowLabel() + seat.getSeatNumber());
    }
}
