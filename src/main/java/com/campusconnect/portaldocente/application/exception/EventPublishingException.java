package com.campusconnect.portaldocente.application.exception;

/**
 * Excepción lanzada cuando ocurre un error al publicar un evento.
 */
public class EventPublishingException extends RuntimeException {

    public EventPublishingException(String message) {
        super(message);
    }

    public EventPublishingException(String message, Throwable cause) {
        super(message, cause);
    }

    public EventPublishingException(Throwable cause) {
        super(cause);
    }
}
