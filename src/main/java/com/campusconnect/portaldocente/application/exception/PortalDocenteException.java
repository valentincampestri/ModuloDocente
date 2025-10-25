package com.campusconnect.portaldocente.application.exception;

/**
 * Excepcion base con codigo de error y mensaje controlado.
 */
public class PortalDocenteException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String userMessage;

    public PortalDocenteException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.userMessage = errorCode.getDefaultMessage();
    }

    public PortalDocenteException(ErrorCode errorCode, String userMessage) {
        super(userMessage);
        this.errorCode = errorCode;
        this.userMessage = userMessage;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getUserMessage() {
        return userMessage;
    }
}
