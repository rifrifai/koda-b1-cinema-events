package com.koda.kodaticket.notification;

public class NotificationClientException extends RuntimeException {

    private final boolean notFound;

    public NotificationClientException(String message, boolean notFound, Throwable cause) {
        super(message, cause);
        this.notFound = notFound;
    }

    public NotificationClientException(String message) {
        this(message, false, null);
    }

    public boolean isNotFound() {
        return notFound;
    }
}
