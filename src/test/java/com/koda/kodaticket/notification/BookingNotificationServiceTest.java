package com.koda.kodaticket.notification;

import com.koda.kodaticket.dto.BookingDetailResponse;
import com.koda.kodaticket.entity.BookingStatus;
import com.koda.kodaticket.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class BookingNotificationServiceTest {

    private BookingService bookingService;
    private BookingNotificationClient client;
    private BookingNotificationService service;

    @BeforeEach
    void setUp() {
        bookingService = mock(BookingService.class);
        client = mock(BookingNotificationClient.class);
        service = new BookingNotificationService(bookingService, client);
    }

    private BookingDetailResponse pendingBooking(Long id) {
        LocalDateTime now = LocalDateTime.of(2026, 12, 20, 10, 0);
        return new BookingDetailResponse(id, BookingStatus.PENDING_PAYMENT, 1L, "Film", "Cinema", "Studio 1",
                now.plusDays(1), new BigDecimal("100000"), now, now.plusMinutes(15), "customer.a", List.of());
    }

    @Test
    void queuedNotificationKeepsBookingPendingPayment() {
        when(bookingService.findMineById("customer.a", 42L)).thenReturn(pendingBooking(42L));
        when(client.getStatus("EVT-42")).thenReturn(new NotificationStatusResponse("EVT-42", "QUEUED", null));

        BookingNotificationStatusResponse response = service.checkStatus("customer.a", 42L);

        assertThat(response.notificationStatus()).isEqualTo("QUEUED");
        assertThat(response.eventId()).isEqualTo("EVT-42");
        assertThat(response.bookingStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);

        // Hanya membaca: tidak ada pay/cancel/perubahan status kursi lewat BookingService
        verify(bookingService).findMineById("customer.a", 42L);
        verifyNoMoreInteractions(bookingService);
    }

    @Test
    void responseWithoutStatusIsReportedAsUnknownAndBookingStaysPendingPayment() {
        when(bookingService.findMineById("customer.a", 42L)).thenReturn(pendingBooking(42L));
        when(client.getStatus("EVT-42")).thenReturn(new NotificationStatusResponse("EVT-42", null, null));

        BookingNotificationStatusResponse response = service.checkStatus("customer.a", 42L);

        assertThat(response.notificationStatus()).isEqualTo(NotificationStatusResponse.UNKNOWN);
        assertThat(response.bookingStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        verifyNoMoreInteractions(bookingService);
    }

    @Test
    void doesNotCallNotificationServiceWhenBookingIsNotOwnedByCaller() {
        when(bookingService.findMineById("customer.b", 42L))
                .thenThrow(new AccessDeniedException("Booking ini bukan milik Anda"));

        assertThatThrownBy(() -> service.checkStatus("customer.b", 42L))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(client);
    }
}
