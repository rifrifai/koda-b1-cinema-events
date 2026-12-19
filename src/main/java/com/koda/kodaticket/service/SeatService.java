package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.BulkSeatRequest;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.SeatRequest;
import com.koda.kodaticket.dto.SeatResponse;
import com.koda.kodaticket.entity.Seat;
import com.koda.kodaticket.entity.Studio;
import com.koda.kodaticket.exception.DuplicateResourceException;
import com.koda.kodaticket.exception.ResourceInUseException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.repository.SeatRepository;
import com.koda.kodaticket.repository.ShowtimeSeatRepository;
import com.koda.kodaticket.repository.StudioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;
    private final StudioRepository studioRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;

    public SeatService(SeatRepository seatRepository, StudioRepository studioRepository,
                       ShowtimeSeatRepository showtimeSeatRepository) {
        this.seatRepository = seatRepository;
        this.studioRepository = studioRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
    }

    public PageResponse<SeatResponse> findByStudio(Long studioId, String row, Pageable pageable) {
        ensureStudioExists(studioId);
        Page<Seat> page = (row == null || row.isBlank())
                ? seatRepository.findByStudioId(studioId, pageable)
                : seatRepository.findByStudioIdAndRowLabelIgnoreCase(studioId, row.trim(), pageable);
        return PageResponse.from(page.map(seat -> SeatResponse.from(seat, studioId)));
    }

    @Transactional
    public SeatResponse create(Long studioId, SeatRequest request) {
        Studio studio = getStudioReference(studioId);
        String row = request.rowLabel().trim().toUpperCase(Locale.ROOT);
        Integer number = request.seatNumber();

        if (seatRepository.existsByStudioIdAndRowLabelIgnoreCaseAndSeatNumber(studioId, row, number)) {
            throw new DuplicateResourceException("Kursi " + row + number + " sudah ada pada studio ini");
        }
        Seat saved = seatRepository.save(new Seat(studio, row, number));
        return SeatResponse.from(saved, studioId);
    }

    @Transactional
    public List<SeatResponse> generate(Long studioId, BulkSeatRequest request) {
        Studio studio = getStudioReference(studioId);

        Set<String> existingCodes = seatRepository.findAllByStudioId(studioId).stream()
                .map(seat -> seat.getRowLabel() + seat.getSeatNumber())
                .collect(Collectors.toSet());

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.rows(); r++) {
            String row = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= request.seatsPerRow(); n++) {
                if (existingCodes.contains(row + n)) {
                    throw new DuplicateResourceException("Kursi " + row + n + " sudah ada pada studio ini");
                }
                seats.add(new Seat(studio, row, n));
            }
        }
        return seatRepository.saveAll(seats).stream()
                .map(seat -> SeatResponse.from(seat, studioId))
                .toList();
    }

    @Transactional
    public void delete(Long studioId, Long seatId) {
        Seat seat = seatRepository.findById(seatId)
                .filter(s -> s.getStudio().getId().equals(studioId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Kursi dengan id " + seatId + " tidak ditemukan pada studio " + studioId));
        if (showtimeSeatRepository.existsBySeatId(seatId)) {
            throw new ResourceInUseException("Kursi sudah menjadi bagian dari seat inventory jadwal tayang");
        }
        seatRepository.delete(seat);
    }

    private void ensureStudioExists(Long studioId) {
        if (!studioRepository.existsById(studioId)) {
            throw new ResourceNotFoundException("Studio dengan id " + studioId + " tidak ditemukan");
        }
    }

    private Studio getStudioReference(Long studioId) {
        ensureStudioExists(studioId);
        return studioRepository.getReferenceById(studioId);
    }
}
