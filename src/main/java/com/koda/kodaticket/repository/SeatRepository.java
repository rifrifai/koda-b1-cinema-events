package com.koda.kodaticket.repository;

import com.koda.kodaticket.entity.Seat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    Page<Seat> findByStudioId(Long studioId, Pageable pageable);

    Page<Seat> findByStudioIdAndRowLabelIgnoreCase(Long studioId, String rowLabel, Pageable pageable);

    List<Seat> findAllByStudioId(Long studioId);

    boolean existsByStudioIdAndRowLabelIgnoreCaseAndSeatNumber(Long studioId, String rowLabel, Integer seatNumber);
}
