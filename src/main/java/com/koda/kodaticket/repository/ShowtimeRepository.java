package com.koda.kodaticket.repository;

import com.koda.kodaticket.dto.ShowtimeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.koda.kodaticket.entity.Showtime;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    /**
     * Derived query untuk deteksi jadwal bertabrakan pada studio yang sama.
     * Dua rentang waktu bertabrakan jika: existing.start < newEnd DAN existing.end > newStart.
     * (Buffer dihitung di service dengan menggeser newStart / newEnd.)
     */
    boolean existsByStudioIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long studioId, LocalDateTime endLimit, LocalDateTime startLimit);

    boolean existsByMovieId(Long movieId);

    boolean existsByStudioId(Long studioId);

    boolean existsByStudioCinemaId(Long cinemaId);

    /**
     * JPQL + DTO Projection + pagination + sorting + filter opsional.
     * Satu query (ditambah satu count query) untuk seluruh halaman, tanpa lazy loading.
     */
    @Query(value = """
            select new com.koda.kodaticket.dto.ShowtimeResponse(
                s.id, m.id, m.title, c.id, c.name, st.id, st.name, s.startTime, s.endTime, s.price)
            from Showtime s
                join s.movie m
                join s.studio st
                join st.cinema c
            where (:movieId is null or m.id = :movieId)
              and (:cinemaId is null or c.id = :cinemaId)
              and (:studioId is null or st.id = :studioId)
              and s.startTime >= :from
              and s.startTime < :to
            """,
            countQuery = """
            select count(s)
            from Showtime s
                join s.movie m
                join s.studio st
                join st.cinema c
            where (:movieId is null or m.id = :movieId)
              and (:cinemaId is null or c.id = :cinemaId)
              and (:studioId is null or st.id = :studioId)
              and s.startTime >= :from
              and s.startTime < :to
            """)
    Page<ShowtimeResponse> search(@Param("movieId") Long movieId,
                                  @Param("cinemaId") Long cinemaId,
                                  @Param("studioId") Long studioId,
                                  @Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to,
                                  Pageable pageable);

    @Query("""
            select new com.koda.kodaticket.dto.ShowtimeResponse(
                s.id, m.id, m.title, c.id, c.name, st.id, st.name, s.startTime, s.endTime, s.price)
            from Showtime s
                join s.movie m
                join s.studio st
                join st.cinema c
            where s.id = :id
            """)
    Optional<ShowtimeResponse> findResponseById(@Param("id") Long id);
}
