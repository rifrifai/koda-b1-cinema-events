package com.koda.kodaticket.event;

import com.koda.kodaticket.config.BookingProperties;
import com.koda.kodaticket.dto.BookingRequest;
import com.koda.kodaticket.dto.BookingSummaryResponse;
import com.koda.kodaticket.entity.Booking;
import com.koda.kodaticket.entity.BookingStatus;
import com.koda.kodaticket.entity.Showtime;
import com.koda.kodaticket.entity.User;
import com.koda.kodaticket.exception.SeatUnavailableException;
import com.koda.kodaticket.notification.BookingHeldNotificationListener;
import com.koda.kodaticket.notification.NotificationMessage;
import com.koda.kodaticket.notification.NotificationSender;
import com.koda.kodaticket.repository.BookingRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import com.koda.kodaticket.repository.ShowtimeSeatRepository;
import com.koda.kodaticket.repository.UserRepository;
import com.koda.kodaticket.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Menguji perilaku transaksi dengan BookingService asli (proxy @Transactional) dan listener asli.
 * Repository dan NotificationSender di-mock; transaction manager tiruan menghitung commit/rollback,
 * jadi tes ini berjalan tanpa database.
 */
@SpringJUnitConfig(BookingHeldEventTest.TestConfig.class)
class BookingHeldEventTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-20T03:00:00Z"), ZoneId.of("Asia/Jakarta"));

    @Autowired private BookingService bookingService;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private ShowtimeRepository showtimeRepository;
    @Autowired private ShowtimeSeatRepository showtimeSeatRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private NotificationSender notificationSender;
    @Autowired private CountingTransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        Mockito.reset(bookingRepository, showtimeRepository, showtimeSeatRepository, userRepository,
                notificationSender);
        transactionManager.reset();

        User user = new User("customer.a", "a@example.com", "hash", "Customer A");
        LocalDateTime start = LocalDateTime.now(CLOCK).plusDays(1);
        Showtime showtime = new Showtime(null, null, start, start.plusMinutes(120), new BigDecimal("50000"));
        ReflectionTestUtils.setField(showtime, "id", 7L);

        when(userRepository.findByUsernameIgnoreCase("customer.a")).thenReturn(Optional.of(user));
        when(showtimeRepository.findById(7L)).thenReturn(Optional.of(showtime));
        when(showtimeSeatRepository.countByShowtimeIdAndIdIn(eq(7L), anyCollection())).thenReturn(2L);
        when(showtimeSeatRepository.holdSeats(eq(7L), anyCollection())).thenReturn(2);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            ReflectionTestUtils.setField(booking, "id", 42L);
            return booking;
        });
        when(bookingRepository.findSummaryById(42L)).thenReturn(Optional.of(summary()));
        when(bookingRepository.findItemsByBookingId(42L)).thenReturn(List.of());
    }

    private BookingSummaryResponse summary() {
        LocalDateTime now = LocalDateTime.now(CLOCK);
        return new BookingSummaryResponse(42L, BookingStatus.PENDING_PAYMENT, 7L, "Film", "Cinema", "Studio 1",
                now.plusDays(1), new BigDecimal("100000"), now, now.plusMinutes(15), "customer.a");
    }

    private BookingRequest request() {
        return new BookingRequest(7L, List.of(11L, 12L));
    }

    @Test
    void successfulBookingSendsBookingHeldNotificationOnceAfterCommit() {
        // Saat pesan dikirim, transaksi harus sudah ter-commit
        doAnswer(invocation -> {
            assertThat(transactionManager.commits()).as("pesan hanya boleh dikirim setelah commit").isEqualTo(1);
            return null;
        }).when(notificationSender).send(any(NotificationMessage.class));

        var response = bookingService.create("customer.a", request());

        assertThat(response.status()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        assertThat(transactionManager.commits()).isEqualTo(1);
        assertThat(transactionManager.rollbacks()).isZero();

        ArgumentCaptor<NotificationMessage> captor = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notificationSender, times(1)).send(captor.capture());
        NotificationMessage message = captor.getValue();
        assertThat(message.type()).isEqualTo(NotificationMessage.BOOKING_HELD);
        assertThat(message.eventId()).isEqualTo("EVT-42");
        assertThat(message.bookingId()).isEqualTo(42L);
        assertThat(message.recipientEmail()).isEqualTo("a@example.com");
    }

    @Test
    void rolledBackBookingDoesNotSendAnyNotification() {
        // Event sudah diterbitkan (setelah save), lalu langkah berikutnya gagal -> rollback
        when(bookingRepository.findSummaryById(42L))
                .thenThrow(new IllegalStateException("simulasi kegagalan database"));

        assertThatThrownBy(() -> bookingService.create("customer.a", request()))
                .isInstanceOf(IllegalStateException.class);

        verify(bookingRepository).save(any(Booking.class)); // booking sempat disimpan, event sempat diterbitkan
        assertThat(transactionManager.rollbacks()).isEqualTo(1);
        assertThat(transactionManager.commits()).isZero();
        verifyNoInteractions(notificationSender);
    }

    @Test
    void rejectedBookingDoesNotSendAnyNotification() {
        when(showtimeSeatRepository.holdSeats(eq(7L), anyCollection())).thenReturn(1); // satu kursi sudah diambil

        assertThatThrownBy(() -> bookingService.create("customer.a", request()))
                .isInstanceOf(SeatUnavailableException.class);

        verify(bookingRepository, never()).save(any(Booking.class));
        assertThat(transactionManager.rollbacks()).isEqualTo(1);
        verifyNoInteractions(notificationSender);
    }

    // ------------------------------------------------------------------

    @Configuration
    @EnableTransactionManagement
    static class TestConfig {

        @Bean
        CountingTransactionManager transactionManager() {
            return new CountingTransactionManager();
        }

        @Bean BookingRepository bookingRepository() { return Mockito.mock(BookingRepository.class); }
        @Bean ShowtimeRepository showtimeRepository() { return Mockito.mock(ShowtimeRepository.class); }
        @Bean ShowtimeSeatRepository showtimeSeatRepository() { return Mockito.mock(ShowtimeSeatRepository.class); }
        @Bean UserRepository userRepository() { return Mockito.mock(UserRepository.class); }
        @Bean NotificationSender notificationSender() { return Mockito.mock(NotificationSender.class); }

        @Bean
        BookingHeldNotificationListener bookingHeldNotificationListener(NotificationSender sender) {
            return new BookingHeldNotificationListener(sender);
        }

        @Bean
        BookingService bookingService(BookingRepository bookingRepository,
                                      ShowtimeRepository showtimeRepository,
                                      ShowtimeSeatRepository showtimeSeatRepository,
                                      UserRepository userRepository,
                                      ApplicationEventPublisher eventPublisher) {
            return new BookingService(bookingRepository, showtimeRepository, showtimeSeatRepository,
                    userRepository, new BookingProperties(15, 6, 60_000), CLOCK, eventPublisher);
        }
    }

    /** Transaction manager tiruan: tanpa resource, hanya menghitung commit dan rollback. */
    static class CountingTransactionManager extends AbstractPlatformTransactionManager {

        private final AtomicInteger commits = new AtomicInteger();
        private final AtomicInteger rollbacks = new AtomicInteger();

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            commits.incrementAndGet();
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            rollbacks.incrementAndGet();
        }

        int commits() { return commits.get(); }
        int rollbacks() { return rollbacks.get(); }

        void reset() {
            commits.set(0);
            rollbacks.set(0);
        }
    }
}
