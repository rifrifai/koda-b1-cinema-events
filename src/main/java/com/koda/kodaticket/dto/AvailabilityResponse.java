package com.koda.kodaticket.dto;

public record AvailabilityResponse(
        Long showtimeId,
        long totalSeats,
        long availableSeats,
        long heldSeats,
        long bookedSeats
) {
}
