package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.StudioRequest;
import com.koda.kodaticket.dto.StudioResponse;
import com.koda.kodaticket.entity.Cinema;
import com.koda.kodaticket.entity.Studio;
import com.koda.kodaticket.entity.StudioType;
import com.koda.kodaticket.exception.DuplicateResourceException;
import com.koda.kodaticket.exception.ResourceInUseException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.repository.CinemaRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import com.koda.kodaticket.repository.StudioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudioService {

    private final StudioRepository studioRepository;
    private final CinemaRepository cinemaRepository;
    private final ShowtimeRepository showtimeRepository;

    public StudioService(StudioRepository studioRepository, CinemaRepository cinemaRepository,
                         ShowtimeRepository showtimeRepository) {
        this.studioRepository = studioRepository;
        this.cinemaRepository = cinemaRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public PageResponse<StudioResponse> findByCinema(Long cinemaId, String name, StudioType type, Pageable pageable) {
        if (!cinemaRepository.existsById(cinemaId)) {
            throw new ResourceNotFoundException("Cinema dengan id " + cinemaId + " tidak ditemukan");
        }
        String nameFilter = name == null ? "" : name.trim();
        Page<Studio> page = (type == null)
                ? studioRepository.findByCinemaIdAndNameContainingIgnoreCase(cinemaId, nameFilter, pageable)
                : studioRepository.findByCinemaIdAndNameContainingIgnoreCaseAndStudioType(
                        cinemaId, nameFilter, type, pageable);
        return PageResponse.from(page.map(StudioResponse::from));
    }

    public StudioResponse findById(Long id) {
        return StudioResponse.from(getStudio(id));
    }

    @Transactional
    public StudioResponse create(Long cinemaId, StudioRequest request) {
        Cinema cinema = cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema dengan id " + cinemaId + " tidak ditemukan"));
        String name = request.name().trim();
        if (studioRepository.existsByCinemaIdAndNameIgnoreCase(cinemaId, name)) {
            throw new DuplicateResourceException(
                    "Studio '" + name + "' sudah ada pada cinema '" + cinema.getName() + "'");
        }
        Studio studio = new Studio(cinema, name, request.studioType());
        return StudioResponse.from(studioRepository.save(studio));
    }

    @Transactional
    public StudioResponse update(Long id, StudioRequest request) {
        Studio studio = getStudio(id);
        String name = request.name().trim();
        if (studioRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(studio.getCinema().getId(), name, id)) {
            throw new DuplicateResourceException(
                    "Studio '" + name + "' sudah ada pada cinema '" + studio.getCinema().getName() + "'");
        }
        studio.setName(name);
        studio.setStudioType(request.studioType());
        return StudioResponse.from(studio);
    }

    @Transactional
    public void delete(Long id) {
        Studio studio = getStudio(id);
        if (showtimeRepository.existsByStudioId(id)) {
            throw new ResourceInUseException("Studio masih memiliki jadwal tayang dan tidak bisa dihapus");
        }
        studioRepository.delete(studio);
    }

    private Studio getStudio(Long id) {
        return studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio dengan id " + id + " tidak ditemukan"));
    }
}
