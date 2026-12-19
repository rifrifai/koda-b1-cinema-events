package com.koda.kodaticket.controller;

import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.dto.StudioRequest;
import com.koda.kodaticket.dto.StudioResponse;
import com.koda.kodaticket.entity.StudioType;
import com.koda.kodaticket.service.StudioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StudioController {

    private final StudioService studioService;

    public StudioController(StudioService studioService) {
        this.studioService = studioService;
    }

    @GetMapping("/cinemas/{cinemaId}/studios")
    public PageResponse<StudioResponse> findByCinema(
            @PathVariable Long cinemaId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) StudioType type,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return studioService.findByCinema(cinemaId, name, type, pageable);
    }

    @PostMapping("/cinemas/{cinemaId}/studios")
    @ResponseStatus(HttpStatus.CREATED)
    public StudioResponse create(@PathVariable Long cinemaId, @Valid @RequestBody StudioRequest request) {
        return studioService.create(cinemaId, request);
    }

    @GetMapping("/studios/{id}")
    public StudioResponse findById(@PathVariable Long id) {
        return studioService.findById(id);
    }

    @PutMapping("/studios/{id}")
    public StudioResponse update(@PathVariable Long id, @Valid @RequestBody StudioRequest request) {
        return studioService.update(id, request);
    }

    @DeleteMapping("/studios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studioService.delete(id);
    }
}
