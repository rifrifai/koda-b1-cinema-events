package com.koda.kodaticket.repository;

import com.koda.kodaticket.dto.BookingItemResponse;
import com.koda.kodaticket.dto.BookingSummaryResponse;
import com.koda.kodaticket.entity.Booking;
import com.koda.kodaticket.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByShowtimeId(Long showtimeId);

    // ---------- Resource ownership ----------

    @Query("select b.user.username from Booking b where b.id = :id")
    Optional<String> findOwnerUsername(@Param("id") Long id);

    // ---------- Projection ----------

    @Query("""
            select new com.koda.kodaticket.dto.BookingSummaryResponse(
                b.id, b.status, sh.id, m.title, c.name, st.name, sh.startTime,
                b.totalAmount, b.createdAt, b.expiresAt, u.username)
            from Booking b
                join b.user u
                join b.showtime sh
                join sh.movie m
                join sh.studio st
                join st.cinema c
            where b.id = :id
            """)
    Optional<BookingSummaryResponse> findSummaryById(@Param("id") Long id);

    @Query(value = """
            select new com.koda.kodaticket.dto.BookingSummaryResponse(
                b.id, b.status, sh.id, m.title, c.name, st.name, sh.startTime,
                b.totalAmount, b.createdAt, b.expiresAt, u.username)
            from Booking b
                join b.user u
                join b.showtime sh
                join sh.movie m
                join sh.studio st
                join st.cinema c
            where u.username = :username
            """,
            countQuery = "select count(b) from Booking b join b.user u where u.username = :username")
    Page<BookingSummaryResponse> findSummariesByUsername(@Param("username") String username, Pageable pageable);

    @Query(value = """
            select new com.koda.kodaticket.dto.BookingSummaryResponse(
                b.id, b.status, sh.id, m.title, c.name, st.name, sh.startTime,
                b.totalAmount, b.createdAt, b.expiresAt, u.username)
            from Booking b
                join b.user u
                join b.showtime sh
                join sh.movie m
                join sh.studio st
                join st.cinema c
            """,
            countQuery = "select count(b) from Booking b")
    Page<BookingSummaryResponse> findAllSummaries(Pageable pageable);

    @Query(value = """
            select new com.koda.kodaticket.dto.BookingSummaryResponse(
                b.id, b.status, sh.id, m.title, c.name, st.name, sh.startTime,
                b.totalAmount, b.createdAt, b.expiresAt, u.username)
            from Booking b
                join b.user u
                join b.showtime sh
                join sh.movie m
                join sh.studio st
                join st.cinema c
            where b.status = :status
            """,
            countQuery = "select count(b) from Booking b where b.status = :status")
    Page<BookingSummaryResponse> findSummariesByStatus(@Param("status") BookingStatus status, Pageable pageable);

    @Query("""
            select new com.koda.kodaticket.dto.BookingItemResponse(
                bi.id, ss.id, se.rowLabel, se.seatNumber, bi.price)
            from BookingItem bi
                join bi.showtimeSeat ss
                join ss.seat se
            where bi.booking.id = :bookingId
            order by se.rowLabel, se.seatNumber
            """)
    List<BookingItemResponse> findItemsByBookingId(@Param("bookingId") Long bookingId);

    // ---------- Atomic status transition ----------

    /**
     * Pindah status hanya jika status saat ini cocok DAN batas waktu belum lewat.
     * Mengembalikan jumlah baris yang berubah (0 = gagal, 1 = berhasil), sehingga dua request
     * bersamaan (mis. bayar vs expire) tidak bisa sama-sama berhasil.
     */
    @Modifying(flushAutomatically = true)
    @Query("""
            update Booking b set b.status = :to
            where b.id = :id and b.status = :from and b.expiresAt > :now
            """)
    int transitionIfNotExpired(@Param("id") Long id, @Param("from") BookingStatus from,
                               @Param("to") BookingStatus to, @Param("now") LocalDateTime now);

    @Modifying(flushAutomatically = true)
    @Query("update Booking b set b.status = :to where b.id = :id and b.status = :from")
    int transition(@Param("id") Long id, @Param("from") BookingStatus from, @Param("to") BookingStatus to);

    /**
     * Menandai semua booking yang lewat batas waktu sebagai EXPIRED dalam satu statement dan
     * mengembalikan id-nya (PostgreSQL: UPDATE ... RETURNING).
     */
    @Query(value = """
            UPDATE bookings SET status = 'EXPIRED'
            WHERE status = 'PENDING_PAYMENT' AND expires_at <= :now
            RETURNING id
            """, nativeQuery = true)
    List<Long> expireOverdue(@Param("now") LocalDateTime now);
}
