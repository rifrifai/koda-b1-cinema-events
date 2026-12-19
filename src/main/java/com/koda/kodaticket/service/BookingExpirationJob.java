package com.koda.kodaticket.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingExpirationJob {

    private static final Logger log = LoggerFactory.getLogger(BookingExpirationJob.class);

    private final BookingService bookingService;

    public BookingExpirationJob(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(fixedDelayString = "${booking.expiration-check-interval-ms:60000}")
    public void expireOverdueBookings() {
        try {
            int expired = bookingService.expireOverdue();
            if (expired > 0) {
                log.info("{} booking kedaluwarsa, kursi dikembalikan menjadi AVAILABLE", expired);
            }
        } catch (RuntimeException ex) {
            log.error("Gagal memproses booking kedaluwarsa", ex);
        }
    }
}
