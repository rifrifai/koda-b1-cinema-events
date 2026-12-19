package com.koda.kodaticket.controller;

import com.koda.kodaticket.dto.BulkSeatRequest;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.SeatRequest;
import com.koda.kodaticket.dto.SeatResponse;
import com.koda.kodaticket.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

import java.util.List;

@RestController
@RequestMapping("/api/studios/{studioId}/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public PageResponse<SeatResponse> findByStudio(
            @PathVariable Long studioId,
            @RequestParam(required = false) String row,
            @PageableDefault(size = 20, sort = {"rowLabel", "seatNumber"}) Pageable pageable) {
        return seatService.findByStudio(studioId, row, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatResponse create(@PathVariable Long studioId, @Valid @RequestBody SeatRequest request) {
        return seatService.create(studioId, request);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<SeatResponse> generate(@PathVariable Long studioId, @Valid @RequestBody BulkSeatRequest request) {
        return seatService.generate(studioId, request);
    }

    @DeleteMapping("/{seatId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long studioId, @PathVariable Long seatId) {
        seatService.delete(studioId, seatId);
    }
}
