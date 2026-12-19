package com.koda.kodaticket.service;

import com.koda.kodaticket.config.BookingProperties;
import com.koda.kodaticket.dto.BookingDetailResponse;
import com.koda.kodaticket.dto.BookingRequest;
import com.koda.kodaticket.dto.BookingSummaryResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.entity.Booking;
import com.koda.kodaticket.entity.BookingStatus;
import com.koda.kodaticket.entity.Showtime;
import com.koda.kodaticket.entity.User;
import com.koda.kodaticket.event.BookingHeldEvent;
import com.koda.kodaticket.exception.BusinessRuleException;
import com.koda.kodaticket.exception.InvalidBookingStateException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.exception.SeatUnavailableException;
import com.koda.kodaticket.repository.BookingRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import com.koda.kodaticket.repository.ShowtimeSeatRepository;
import com.koda.kodaticket.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class BookingService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "createdAt", "totalAmount");

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final UserRepository userRepository;
    private final BookingProperties properties;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    public BookingService(BookingRepository bookingRepository,
                          ShowtimeRepository showtimeRepository,
                          ShowtimeSeatRepository showtimeSeatRepository,
                          UserRepository userRepository,
                          BookingProperties properties,
                          Clock clock,
                          ApplicationEventPublisher eventPublisher) {
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
        this.userRepository = userRepository;
        this.properties = properties;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    // ------------------------------------------------------------------
    // Customer
    // ------------------------------------------------------------------

    /**
     * Membuat Booking untuk satu atau beberapa kursi dalam satu transaksi.
     * Jika salah satu kursi gagal di-hold, seluruh transaksi di-rollback (tidak ada kursi yang "nyangkut").
     */
    @Transactional
    public BookingDetailResponse create(String username, BookingRequest request) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .filter(User::isEnabled)
                .orElseThrow(() -> new BadCredentialsException("Pengguna tidak ditemukan atau tidak aktif"));
        Showtime showtime = showtimeRepository.findById(request.showtimeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jadwal dengan id " + request.showtimeId() + " tidak ditemukan"));

        LocalDateTime now = LocalDateTime.now(clock);
        if (!showtime.getStartTime().isAfter(now)) {
            throw new BusinessRuleException("Jadwal sudah dimulai, kursi tidak dapat dipesan lagi");
        }

        List<Long> seatIds = request.showtimeSeatIds();
        List<Long> distinctIds = seatIds.stream().distinct().toList();
        if (distinctIds.size() != seatIds.size()) {
            throw new BusinessRuleException("Daftar kursi mengandung id yang duplikat");
        }
        if (distinctIds.size() > properties.maxSeatsPerBooking()) {
            throw new BusinessRuleException(
                    "Maksimal " + properties.maxSeatsPerBooking() + " kursi dalam satu booking");
        }
        if (showtimeSeatRepository.countByShowtimeIdAndIdIn(showtime.getId(), distinctIds) != distinctIds.size()) {
            throw new ResourceNotFoundException("Satu atau lebih kursi tidak ditemukan pada jadwal ini");
        }

        // Atomic update AVAILABLE -> HELD. Mencegah double booking tanpa lock manual.
        int held = showtimeSeatRepository.holdSeats(showtime.getId(), distinctIds);
        if (held != distinctIds.size()) {
            throw new SeatUnavailableException(
                    "Satu atau lebih kursi sudah tidak tersedia, silakan pilih kursi lain");
        }

        BigDecimal price = showtime.getPrice();
        Booking booking = new Booking(user, showtime, now, now.plusMinutes(properties.holdMinutes()),
                price.multiply(BigDecimal.valueOf(distinctIds.size())));
        for (Long seatId : distinctIds) {
            booking.addItem(showtimeSeatRepository.getReferenceById(seatId), price);
        }
        bookingRepository.save(booking);

        // Event diterbitkan DI DALAM transaksi. Listener ber-fase AFTER_COMMIT baru dijalankan setelah
        // commit berhasil; jika transaksi di-rollback, event dibuang dan tidak ada pesan terkirim.
        eventPublisher.publishEvent(new BookingHeldEvent(
                booking.getId(), user.getUsername(), user.getEmail(), showtime.getId(),
                distinctIds.size(), booking.getTotalAmount(), booking.getExpiresAt(), now));

        return getDetail(booking.getId());
    }

    public PageResponse<BookingSummaryResponse> findMine(String username, Pageable pageable) {
        return PageResponse.from(bookingRepository.findSummariesByUsername(username, sanitize(pageable)));
    }

    public BookingDetailResponse findMineById(String username, Long id) {
        assertOwner(username, id);
        return getDetail(id);
    }

    /** Simulasi pembayaran: PENDING_PAYMENT -> PAID, kursi HELD -> BOOKED. */
    @Transactional
    public BookingDetailResponse pay(String username, Long id) {
        assertOwner(username, id);
        int updated = bookingRepository.transitionIfNotExpired(
                id, BookingStatus.PENDING_PAYMENT, BookingStatus.PAID, LocalDateTime.now(clock));
        if (updated == 0) {
            throw invalidState(id, "dibayar");
        }
        showtimeSeatRepository.confirmSeatsOf(id);
        return getDetail(id);
    }

    /** Pembatalan oleh pemilik: PENDING_PAYMENT -> CANCELLED, kursi HELD -> AVAILABLE. */
    @Transactional
    public BookingDetailResponse cancel(String username, Long id) {
        assertOwner(username, id);
        int updated = bookingRepository.transition(id, BookingStatus.PENDING_PAYMENT, BookingStatus.CANCELLED);
        if (updated == 0) {
            throw invalidState(id, "dibatalkan");
        }
        showtimeSeatRepository.releaseSeatsOf(List.of(id));
        return getDetail(id);
    }

    // ------------------------------------------------------------------
    // Admin (CINEMA_ADMIN / SUPER_ADMIN)
    // ------------------------------------------------------------------

    public PageResponse<BookingSummaryResponse> findAll(BookingStatus status, Pageable pageable) {
        Pageable safe = sanitize(pageable);
        return PageResponse.from(status == null
                ? bookingRepository.findAllSummaries(safe)
                : bookingRepository.findSummariesByStatus(status, safe));
    }

    public BookingDetailResponse findById(Long id) {
        return getDetail(id);
    }

    // ------------------------------------------------------------------
    // Expiration (dipanggil oleh BookingExpirationJob)
    // ------------------------------------------------------------------

    /**
     * Booking PENDING_PAYMENT yang melewati expiresAt menjadi EXPIRED dan kursinya kembali AVAILABLE.
     * Berjalan dalam satu transaksi: status booking dan status kursi tidak mungkin tidak sinkron.
     */
    @Transactional
    public int expireOverdue() {
        List<Long> expiredIds = bookingRepository.expireOverdue(LocalDateTime.now(clock));
        if (expiredIds.isEmpty()) {
            return 0;
        }
        showtimeSeatRepository.releaseSeatsOf(expiredIds);
        return expiredIds.size();
    }

    // ------------------------------------------------------------------

    private BookingDetailResponse getDetail(Long id) {
        BookingSummaryResponse summary = bookingRepository.findSummaryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking dengan id " + id + " tidak ditemukan"));
        return BookingDetailResponse.of(summary, bookingRepository.findItemsByBookingId(id));
    }

    /** Resource ownership validation: customer hanya boleh mengakses booking miliknya sendiri. */
    private void assertOwner(String username, Long bookingId) {
        String owner = bookingRepository.findOwnerUsername(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking dengan id " + bookingId + " tidak ditemukan"));
        if (!owner.equalsIgnoreCase(username)) {
            throw new AccessDeniedException("Booking ini bukan milik Anda");
        }
    }

    private InvalidBookingStateException invalidState(Long id, String action) {
        BookingStatus current = bookingRepository.findSummaryById(id)
                .map(BookingSummaryResponse::status)
                .orElse(null);
        if (current == BookingStatus.PENDING_PAYMENT) {
            return new InvalidBookingStateException("Batas waktu pembayaran booking " + id + " sudah lewat");
        }
        return new InvalidBookingStateException(
                "Booking " + id + " berstatus " + current + " sehingga tidak dapat " + action);
    }

    private Pageable sanitize(Pageable pageable) {
        List<Sort.Order> orders = new ArrayList<>();
        for (Sort.Order order : pageable.getSort()) {
            if (SORTABLE_FIELDS.contains(order.getProperty())) {
                orders.add(order);
            }
        }
        if (orders.isEmpty()) {
            orders.add(Sort.Order.desc("createdAt"));
        }
        orders.add(Sort.Order.desc("id"));
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
    }
}
