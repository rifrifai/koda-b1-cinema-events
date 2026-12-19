package com.koda.kodaticket.notification;

public record NotificationMessage(
        String eventId,
        String type,
        Long bookingId,
        String recipientUsername,
        String recipientEmail,
        String body
) {
    public static final String BOOKING_HELD = "BOOKING_HELD";
}
