package com.koda.kodaticket.notification;

import com.koda.kodaticket.entity.BookingStatus;

public record BookingNotificationStatusResponse(
        Long bookingId,
        BookingStatus bookingStatus,
        String eventId,
        String notificationStatus,
        String message
) {
}
