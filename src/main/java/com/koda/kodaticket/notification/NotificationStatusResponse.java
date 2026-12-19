package com.koda.kodaticket.notification;

/**
 * DTO untuk respons GET /notifications/{eventId} dari layanan notifikasi.
 * Field {@code status} bisa tidak ada pada respons (bernilai null).
 */
public record NotificationStatusResponse(String eventId, String status, String message) {

    public static final String UNKNOWN = "UNKNOWN";

    public boolean hasStatus() {
        return status != null && !status.isBlank();
    }

    public String statusOrUnknown() {
        return hasStatus() ? status : UNKNOWN;
    }
}
