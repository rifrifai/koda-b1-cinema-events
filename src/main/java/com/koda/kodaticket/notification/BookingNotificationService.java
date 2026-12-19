package com.koda.kodaticket.notification;

import com.koda.kodaticket.dto.BookingDetailResponse;
import com.koda.kodaticket.service.BookingService;
import org.springframework.stereotype.Service;

@Service
public class BookingNotificationService {

    private final BookingService bookingService;
    private final BookingNotificationClient notificationClient;

    public BookingNotificationService(BookingService bookingService, BookingNotificationClient notificationClient) {
        this.bookingService = bookingService;
        this.notificationClient = notificationClient;
    }

    /**
     * Mengecek status notifikasi booking milik pemanggil. Operasi ini hanya membaca:
     * status booking (PENDING_PAYMENT) dan status kursi (HELD) tidak diubah.
     */
    public BookingNotificationStatusResponse checkStatus(String username, Long bookingId) {
        // Sekaligus memvalidasi kepemilikan booking (403 jika bukan milik pemanggil)
        BookingDetailResponse booking = bookingService.findMineById(username, bookingId);

        String eventId = NotificationEvents.eventIdFor(bookingId);
        NotificationStatusResponse notification = notificationClient.getStatus(eventId);

        return new BookingNotificationStatusResponse(
                bookingId, booking.status(), eventId, notification.statusOrUnknown(), notification.message());
    }
}
