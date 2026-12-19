package com.koda.kodaticket.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification")
public record NotificationProperties(String baseUrl, int connectTimeoutMs, int readTimeoutMs) {
}
