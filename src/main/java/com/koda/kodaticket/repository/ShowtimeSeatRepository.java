package com.koda.kodaticket.repository;

import com.koda.kodaticket.dto.SeatStatusCount;
import com.koda.kodaticket.dto.ShowtimeSeatResponse;
import com.koda.kodaticket.entity.SeatStatus;
import com.koda.kodaticket.entity.ShowtimeSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, Long> {

    /**
     * Membuat seat inventory dengan SATU statement INSERT ... SELECT.
     * Alternatif saveAll(...) per entity akan menghasilkan satu INSERT per kursi, karena
     * Hibernate tidak bisa mem-batch insert pada kolom IDENTITY.
     */
    @Modifying
    @Query(value = """
            INSERT INTO showtime_seats (showtime_id, seat_id, status)
            SELECT CAST(:showtimeId AS BIGINT), se.id, 'AVAILABLE'
            FROM seats se
            WHERE se.studio_id = :studioId
            """, nativeQuery = true)
    int createInventory(@Param("showtimeId") Long showtimeId, @Param("studioId") Long studioId);

    @Query("""
            select new com.koda.kodaticket.dto.ShowtimeSeatResponse(
                ss.id, se.id, se.rowLabel, se.seatNumber, ss.status)
            from ShowtimeSeat ss join ss.seat se
            where ss.showtime.id = :showtimeId
            order by se.rowLabel, se.seatNumber
            """)
    List<ShowtimeSeatResponse> findSeatMap(@Param("showtimeId") Long showtimeId);

    @Query("""
            select new com.koda.kodaticket.dto.ShowtimeSeatResponse(
                ss.id, se.id, se.rowLabel, se.seatNumber, ss.status)
            from ShowtimeSeat ss join ss.seat se
            where ss.showtime.id = :showtimeId and ss.status = :status
            order by se.rowLabel, se.seatNumber
            """)
    List<ShowtimeSeatResponse> findSeatMapByStatus(@Param("showtimeId") Long showtimeId,
                                                   @Param("status") SeatStatus status);

    @Query("""
            select new com.koda.kodaticket.dto.SeatStatusCount(ss.status, count(ss))
            from ShowtimeSeat ss
            where ss.showtime.id = :showtimeId
            group by ss.status
            """)
    List<SeatStatusCount> countByStatus(@Param("showtimeId") Long showtimeId);

    boolean existsByShowtimeIdAndStatusNot(Long showtimeId, SeatStatus status);

    boolean existsBySeatId(Long seatId);

    // ---------- Seat reservation (atomic update) ----------

    long countByShowtimeIdAndIdIn(Long showtimeId, Collection<Long> ids);

    /**
     * Atomic update: hanya kursi yang MASIH {@code from} yang berubah ke {@code to}, dalam satu statement.
     * Dua request bersamaan untuk kursi yang sama: yang kedua menunggu row lock, lalu melihat
     * status sudah berubah sehingga 0 baris terpengaruh. Tidak mungkin keduanya berhasil.
     */
    @Modifying(flushAutomatically = true)
    @Query("""
            update ShowtimeSeat ss set ss.status = :to
            where ss.showtime.id = :showtimeId and ss.id in :ids and ss.status = :from
            """)
    int updateStatus(@Param("showtimeId") Long showtimeId, @Param("ids") Collection<Long> ids,
                     @Param("from") SeatStatus from, @Param("to") SeatStatus to);

    default int holdSeats(Long showtimeId, Collection<Long> ids) {
        return updateStatus(showtimeId, ids, SeatStatus.AVAILABLE, SeatStatus.HELD);
    }

    /** Memindahkan status seluruh kursi milik booking tertentu (kursi yang sedang dalam status {@code from}). */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            UPDATE showtime_seats SET status = :toStatus
            WHERE status = :fromStatus
              AND id IN (SELECT bi.showtime_seat_id FROM booking_items bi WHERE bi.booking_id IN (:bookingIds))
            """, nativeQuery = true)
    int moveSeatsOfBookings(@Param("bookingIds") Collection<Long> bookingIds,
                            @Param("fromStatus") String fromStatus, @Param("toStatus") String toStatus);

    /** Booking dibatalkan / expired: HELD kembali menjadi AVAILABLE. */
    default int releaseSeatsOf(Collection<Long> bookingIds) {
        return moveSeatsOfBookings(bookingIds, SeatStatus.HELD.name(), SeatStatus.AVAILABLE.name());
    }

    /** Booking dibayar: HELD menjadi BOOKED. */
    default int confirmSeatsOf(Long bookingId) {
        return moveSeatsOfBookings(List.of(bookingId), SeatStatus.HELD.name(), SeatStatus.BOOKED.name());
    }
}
