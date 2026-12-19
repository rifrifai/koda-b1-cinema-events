package com.koda.kodaticket.notification;

import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Client ke layanan notifikasi eksternal menggunakan RestClient.
 * Hanya membaca status (GET); tidak mengubah data booking maupun kursi.
 */
public class BookingNotificationClient {

    private final RestClient restClient;

    public BookingNotificationClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /** GET /notifications/{eventId}, dipetakan ke {@link NotificationStatusResponse}. */
    public NotificationStatusResponse getStatus(String eventId) {
        try {
            NotificationStatusResponse body = restClient.get()
                    .uri("/notifications/{eventId}", eventId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(NotificationStatusResponse.class);
            if (body == null) {
                throw new NotificationClientException("Respons kosong dari layanan notifikasi untuk " + eventId);
            }
            return body;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new NotificationClientException(
                    "Notifikasi dengan eventId '" + eventId + "' tidak ditemukan", true, ex);
        } catch (RestClientException ex) {
            throw new NotificationClientException(
                    "Gagal menghubungi layanan notifikasi: " + ex.getMessage(), false, ex);
        }
    }
}
