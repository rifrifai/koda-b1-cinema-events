package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.CinemaRequest;
import com.koda.kodaticket.dto.CinemaResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.entity.Cinema;
import com.koda.kodaticket.exception.DuplicateResourceException;
import com.koda.kodaticket.exception.ResourceInUseException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.repository.CinemaRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CinemaService {

    private final CinemaRepository cinemaRepository;
    private final ShowtimeRepository showtimeRepository;

    public CinemaService(CinemaRepository cinemaRepository, ShowtimeRepository showtimeRepository) {
        this.cinemaRepository = cinemaRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public PageResponse<CinemaResponse> findAll(String name, String city, Pageable pageable) {
        String nameFilter = name == null ? "" : name.trim();
        String cityFilter = city == null ? "" : city.trim();
        return PageResponse.from(
                cinemaRepository
                        .findByNameContainingIgnoreCaseAndCityContainingIgnoreCase(nameFilter, cityFilter, pageable)
                        .map(CinemaResponse::from));
    }

    public CinemaResponse findById(Long id) {
        return CinemaResponse.from(getCinema(id));
    }

    @Transactional
    public CinemaResponse create(CinemaRequest request) {
        String name = request.name().trim();
        if (cinemaRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Cinema dengan nama '" + name + "' sudah ada");
        }
        Cinema cinema = new Cinema(name, request.city().trim(), request.address().trim());
        return CinemaResponse.from(cinemaRepository.save(cinema));
    }

    @Transactional
    public CinemaResponse update(Long id, CinemaRequest request) {
        Cinema cinema = getCinema(id);
        String name = request.name().trim();
        if (cinemaRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Cinema dengan nama '" + name + "' sudah ada");
        }
        cinema.setName(name);
        cinema.setCity(request.city().trim());
        cinema.setAddress(request.address().trim());
        return CinemaResponse.from(cinema);
    }

    @Transactional
    public void delete(Long id) {
        Cinema cinema = getCinema(id);
        if (showtimeRepository.existsByStudioCinemaId(id)) {
            throw new ResourceInUseException("Cinema masih memiliki jadwal tayang dan tidak bisa dihapus");
        }
        cinemaRepository.delete(cinema);
    }

    private Cinema getCinema(Long id) {
        return cinemaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema dengan id " + id + " tidak ditemukan"));
    }
}
