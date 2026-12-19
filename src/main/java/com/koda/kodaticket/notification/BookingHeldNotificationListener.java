package com.koda.kodaticket.notification;

import com.koda.kodaticket.event.BookingHeldEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Memproses BookingHeldEvent HANYA setelah transaksi pembuat booking berhasil di-commit.
 * Jika transaksi di-rollback, listener ini tidak dipanggil sehingga tidak ada pesan terkirim.
 */
@Component
public class BookingHeldNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(BookingHeldNotificationListener.class);

    private final NotificationSender sender;

    public BookingHeldNotificationListener(NotificationSender sender) {
        this.sender = sender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingHeld(BookingHeldEvent event) {
        NotificationMessage message = new NotificationMessage(
                NotificationEvents.eventIdFor(event.bookingId()),
                NotificationMessage.BOOKING_HELD,
                event.bookingId(),
                event.username(),
                event.email(),
                "Kursi Anda ditahan untuk booking " + event.bookingId() + " (" + event.seatCount()
                        + " kursi, total " + event.totalAmount() + "). Selesaikan pembayaran sebelum "
                        + event.expiresAt() + ".");
        try {
            sender.send(message);
        } catch (RuntimeException ex) {
            // Booking sudah ter-commit; kegagalan kirim pesan tidak boleh membuat request gagal.
            log.error("Gagal mengirim notifikasi {} untuk booking {}", message.type(), event.bookingId(), ex);
        }
    }
}
