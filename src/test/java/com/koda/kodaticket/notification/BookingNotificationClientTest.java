package com.koda.kodaticket.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BookingNotificationClientTest {

    private static final String BASE_URL = "http://notification.test";

    private MockRestServiceServer server;
    private BookingNotificationClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new BookingNotificationClient(builder.build());
    }

    @Test
    void mapsQueuedResponseToDto() {
        server.expect(requestTo(BASE_URL + "/notifications/EVT-42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"eventId": "EVT-42", "status": "QUEUED"}
                        """, MediaType.APPLICATION_JSON));

        NotificationStatusResponse response = client.getStatus("EVT-42");

        assertThat(response.eventId()).isEqualTo("EVT-42");
        assertThat(response.status()).isEqualTo("QUEUED");
        assertThat(response.hasStatus()).isTrue();
        assertThat(response.statusOrUnknown()).isEqualTo("QUEUED");
        server.verify();
    }

    @Test
    void handlesResponseWithoutStatusField() {
        server.expect(requestTo(BASE_URL + "/notifications/EVT-42"))
                .andRespond(withSuccess("""
                        {"eventId": "EVT-42"}
                        """, MediaType.APPLICATION_JSON));

        NotificationStatusResponse response = client.getStatus("EVT-42");

        assertThat(response.eventId()).isEqualTo("EVT-42");
        assertThat(response.status()).isNull();
        assertThat(response.hasStatus()).isFalse();
        assertThat(response.statusOrUnknown()).isEqualTo(NotificationStatusResponse.UNKNOWN);
        server.verify();
    }

    @Test
    void ignoresUnknownFieldsInResponse() {
        server.expect(requestTo(BASE_URL + "/notifications/EVT-42"))
                .andRespond(withSuccess("""
                        {"eventId": "EVT-42", "status": "SENT", "channel": "EMAIL", "attempts": 2}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.getStatus("EVT-42").status()).isEqualTo("SENT");
    }

    @Test
    void throwsNotFoundExceptionWhenEventDoesNotExist() {
        server.expect(requestTo(BASE_URL + "/notifications/EVT-99"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.getStatus("EVT-99"))
                .isInstanceOfSatisfying(NotificationClientException.class,
                        ex -> assertThat(ex.isNotFound()).isTrue());
    }

    @Test
    void throwsClientExceptionWhenServiceFails() {
        server.expect(requestTo(BASE_URL + "/notifications/EVT-42"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.getStatus("EVT-42"))
                .isInstanceOfSatisfying(NotificationClientException.class,
                        ex -> assertThat(ex.isNotFound()).isFalse());
    }
}
