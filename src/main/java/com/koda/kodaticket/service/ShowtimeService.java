package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.AvailabilityResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.SeatStatusCount;
import com.koda.kodaticket.dto.ShowtimeRequest;
import com.koda.kodaticket.dto.ShowtimeResponse;
import com.koda.kodaticket.dto.ShowtimeSeatResponse;
import com.koda.kodaticket.entity.Movie;
import com.koda.kodaticket.entity.SeatStatus;
import com.koda.kodaticket.entity.Showtime;
import com.koda.kodaticket.entity.Studio;
import com.koda.kodaticket.exception.BusinessRuleException;
import com.koda.kodaticket.exception.ResourceInUseException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.exception.ScheduleConflictException;
import com.koda.kodaticket.repository.BookingRepository;
import com.koda.kodaticket.repository.MovieRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import com.koda.kodaticket.repository.ShowtimeSeatRepository;
import com.koda.kodaticket.repository.StudioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ShowtimeService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "startTime", "endTime", "price");
    private static final LocalDateTime MIN_TIME = LocalDateTime.of(1970, 1, 1, 0, 0);
    private static final LocalDateTime MAX_TIME = LocalDateTime.of(9999, 12, 31, 0, 0);

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieRepository movieRepository;
    private final StudioRepository studioRepository;
    private final BookingRepository bookingRepository;
    private final long cleaningBufferMinutes;

    public ShowtimeService(ShowtimeRepository showtimeRepository,
                           ShowtimeSeatRepository showtimeSeatRepository,
                           MovieRepository movieRepository,
                           StudioRepository studioRepository,
                           BookingRepository bookingRepository,
                           @Value("${showtime.cleaning-buffer-minutes:0}") long cleaningBufferMinutes) {
        this.showtimeRepository = showtimeRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
        this.movieRepository = movieRepository;
        this.studioRepository = studioRepository;
        this.bookingRepository = bookingRepository;
        this.cleaningBufferMinutes = cleaningBufferMinutes;
    }

    /**
     * Membuat Showtime sekaligus seat inventory dalam satu transaksi.
     * Jika salah satu langkah gagal (mis. studio tanpa kursi), seluruh perubahan di-rollback.
     */
    @Transactional
    public ShowtimeResponse create(ShowtimeRequest request) {
        // 1. Movie dan Studio harus tersedia
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Film dengan id " + request.movieId() + " tidak ditemukan"));
        if (!movie.isActive()) {
            throw new BusinessRuleException("Film '" + movie.getTitle() + "' sedang tidak aktif");
        }
        Studio studio = studioRepository.findById(request.studioId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Studio dengan id " + request.studioId() + " tidak ditemukan"));

        // 2. Hitung jam selesai dan validasi jadwal tidak bertabrakan di studio yang sama
        LocalDateTime start = request.startTime();
        LocalDateTime end = start.plusMinutes(movie.getDurationMinutes());
        validateNoOverlap(studio.getId(), start, end);

        // 3. Simpan showtime
        Showtime showtime = showtimeRepository.save(new Showtime(movie, studio, start, end, request.price()));

        // 4. Seat inventory: satu baris showtime_seats untuk setiap kursi di studio
        int created = showtimeSeatRepository.createInventory(showtime.getId(), studio.getId());
        if (created == 0) {
            throw new BusinessRuleException(
                    "Studio '" + studio.getName() + "' belum memiliki kursi, jadwal tidak dapat dibuat");
        }

        return getResponse(showtime.getId());
    }

    public ShowtimeResponse findById(Long id) {
        return getResponse(id);
    }

    public PageResponse<ShowtimeResponse> search(Long movieId, Long cinemaId, Long studioId,
                                                 LocalDate date, LocalDateTime from, LocalDateTime to,
                                                 Pageable pageable) {
        LocalDateTime rangeStart = from != null ? from : MIN_TIME;
        LocalDateTime rangeEnd = to != null ? to : MAX_TIME;
        if (date != null) {
            rangeStart = date.atStartOfDay();
            rangeEnd = date.plusDays(1).atStartOfDay();
        }
        if (!rangeStart.isBefore(rangeEnd)) {
            throw new BusinessRuleException("Parameter 'from' harus lebih awal dari 'to'");
        }
        return PageResponse.from(
                showtimeRepository.search(movieId, cinemaId, studioId, rangeStart, rangeEnd, sanitize(pageable)));
    }

    public List<ShowtimeSeatResponse> findSeats(Long showtimeId, SeatStatus status) {
        ensureShowtimeExists(showtimeId);
        return status == null
                ? showtimeSeatRepository.findSeatMap(showtimeId)
                : showtimeSeatRepository.findSeatMapByStatus(showtimeId, status);
    }

    public AvailabilityResponse availability(Long showtimeId) {
        ensureShowtimeExists(showtimeId);
        Map<SeatStatus, Long> counts = new EnumMap<>(SeatStatus.class);
        for (SeatStatusCount row : showtimeSeatRepository.countByStatus(showtimeId)) {
            counts.put(row.status(), row.total());
        }
        long available = counts.getOrDefault(SeatStatus.AVAILABLE, 0L);
        long held = counts.getOrDefault(SeatStatus.HELD, 0L);
        long booked = counts.getOrDefault(SeatStatus.BOOKED, 0L);
        return new AvailabilityResponse(showtimeId, available + held + booked, available, held, booked);
    }

    @Transactional
    public void delete(Long id) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jadwal dengan id " + id + " tidak ditemukan"));
        if (showtimeSeatRepository.existsByShowtimeIdAndStatusNot(id, SeatStatus.AVAILABLE)) {
            throw new ResourceInUseException("Jadwal sudah memiliki kursi yang dipesan dan tidak bisa dihapus");
        }
        if (bookingRepository.existsByShowtimeId(id)) {
            throw new ResourceInUseException("Jadwal sudah memiliki riwayat booking dan tidak bisa dihapus");
        }
        showtimeRepository.delete(showtime); // showtime_seats ikut terhapus (ON DELETE CASCADE)
    }

    // ------------------------------------------------------------------

    private void validateNoOverlap(Long studioId, LocalDateTime start, LocalDateTime end) {
        LocalDateTime endLimit = end.plusMinutes(cleaningBufferMinutes);
        LocalDateTime startLimit = start.minusMinutes(cleaningBufferMinutes);
        if (showtimeRepository.existsByStudioIdAndStartTimeLessThanAndEndTimeGreaterThan(
                studioId, endLimit, startLimit)) {
            throw new ScheduleConflictException(
                    "Jadwal bertabrakan dengan penayangan lain di studio ini pada " + start + " - " + end);
        }
    }

    private ShowtimeResponse getResponse(Long id) {
        return showtimeRepository.findResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jadwal dengan id " + id + " tidak ditemukan"));
    }

    private void ensureShowtimeExists(Long id) {
        if (!showtimeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Jadwal dengan id " + id + " tidak ditemukan");
        }
    }

    /** Hanya izinkan sorting pada field yang valid; selain itu pakai urutan default. */
    private Pageable sanitize(Pageable pageable) {
        List<Sort.Order> orders = new ArrayList<>();
        for (Sort.Order order : pageable.getSort()) {
            if (SORTABLE_FIELDS.contains(order.getProperty())) {
                orders.add(order);
            }
        }
        if (orders.isEmpty()) {
            orders.add(Sort.Order.asc("startTime"));
        }
        orders.add(Sort.Order.asc("id")); // tie-breaker agar paging stabil
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
    }
}
