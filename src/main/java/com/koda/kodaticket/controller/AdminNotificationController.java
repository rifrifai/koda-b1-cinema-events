package com.koda.kodaticket.controller;

import com.koda.kodaticket.notification.BookingNotificationClient;
import com.koda.kodaticket.notification.NotificationStatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Untuk CINEMA_ADMIN dan SUPER_ADMIN: cek status notifikasi berdasarkan eventId, contoh EVT-42. */
@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {

    private final BookingNotificationClient notificationClient;

    public AdminNotificationController(BookingNotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    @GetMapping("/{eventId}")
    public NotificationStatusResponse getStatus(@PathVariable String eventId) {
        return notificationClient.getStatus(eventId);
    }
}
