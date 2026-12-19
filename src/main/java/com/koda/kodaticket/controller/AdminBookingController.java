package com.koda.kodaticket.controller;

import com.koda.kodaticket.dto.BookingDetailResponse;
import com.koda.kodaticket.dto.BookingSummaryResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.entity.BookingStatus;
import com.koda.kodaticket.service.BookingService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint untuk CINEMA_ADMIN dan SUPER_ADMIN (dibatasi di SecurityConfig). */
@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;

    public AdminBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public PageResponse<BookingSummaryResponse> findAll(@RequestParam(required = false) BookingStatus status,
                                                        @PageableDefault(size = 10) Pageable pageable) {
        return bookingService.findAll(status, pageable);
    }

    @GetMapping("/{id}")
    public BookingDetailResponse findById(@PathVariable Long id) {
        return bookingService.findById(id);
    }
}
