package com.koda.kodaticket.repository;

import com.koda.kodaticket.entity.Studio;
import com.koda.kodaticket.entity.StudioType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudioRepository extends JpaRepository<Studio, Long> {

    // Cinema di-fetch bersamaan agar DTO mapping tidak memicu N+1 lazy loading
    @EntityGraph(attributePaths = "cinema")
    Optional<Studio> findById(Long id);

    @EntityGraph(attributePaths = "cinema")
    Page<Studio> findByCinemaIdAndNameContainingIgnoreCase(Long cinemaId, String name, Pageable pageable);

    @EntityGraph(attributePaths = "cinema")
    Page<Studio> findByCinemaIdAndNameContainingIgnoreCaseAndStudioType(
            Long cinemaId, String name, StudioType studioType, Pageable pageable);

    boolean existsByCinemaIdAndNameIgnoreCase(Long cinemaId, String name);

    boolean existsByCinemaIdAndNameIgnoreCaseAndIdNot(Long cinemaId, String name, Long id);
}
