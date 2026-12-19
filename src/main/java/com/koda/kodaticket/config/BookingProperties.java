package com.koda.kodaticket.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "booking")
public record BookingProperties(int holdMinutes, int maxSeatsPerBooking, long expirationCheckIntervalMs) {
}
