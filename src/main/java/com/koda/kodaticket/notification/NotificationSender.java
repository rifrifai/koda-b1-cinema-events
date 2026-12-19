package com.koda.kodaticket.notification;

/** Pengirim pesan notifikasi. Implementasi default hanya mencatat log; ganti dengan email/queue/HTTP sesuai kebutuhan. */
public interface NotificationSender {

    void send(NotificationMessage message);
}
