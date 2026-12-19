package com.koda.kodaticket.repository;

import com.koda.kodaticket.entity.Cinema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    // Derived query: filter nama & kota (string kosong = semua)
    Page<Cinema> findByNameContainingIgnoreCaseAndCityContainingIgnoreCase(String name, String city, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
