package com.koda.kodaticket.controller;

import com.koda.kodaticket.dto.AvailabilityResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.ShowtimeRequest;
import com.koda.kodaticket.dto.ShowtimeResponse;
import com.koda.kodaticket.dto.ShowtimeSeatResponse;
import com.koda.kodaticket.entity.SeatStatus;
import com.koda.kodaticket.service.ShowtimeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    public ShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShowtimeResponse create(@Valid @RequestBody ShowtimeRequest request) {
        return showtimeService.create(request);
    }

    @GetMapping
    public PageResponse<ShowtimeResponse> search(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) Long studioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        return showtimeService.search(movieId, cinemaId, studioId, date, from, to, pageable);
    }

    @GetMapping("/{id}")
    public ShowtimeResponse findById(@PathVariable Long id) {
        return showtimeService.findById(id);
    }

    @GetMapping("/{id}/seats")
    public List<ShowtimeSeatResponse> findSeats(@PathVariable Long id,
                                                @RequestParam(required = false) SeatStatus status) {
        return showtimeService.findSeats(id, status);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id) {
        return showtimeService.availability(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        showtimeService.delete(id);
    }
}
