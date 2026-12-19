package com.koda.kodaticket.notification;

public final class NotificationEvents {

    private NotificationEvents() {
    }

    /** Konvensi id event notifikasi untuk sebuah booking, contoh booking 42 -> EVT-42. */
    public static String eventIdFor(Long bookingId) {
        return "EVT-" + bookingId;
    }
}
