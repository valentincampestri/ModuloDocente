package com.campusconnect.portaldocente.infrastructure.rest.error;

import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Manejo centralizado de excepciones.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(PortalDocenteException.class)
    public ResponseEntity<ApiError> handlePortalDocenteException(PortalDocenteException ex) {
        ErrorCode error = ex.getErrorCode();
        HttpStatus status = error.getHttpStatus();
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), error.getCode(), ex.getUserMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> formatFieldError(fieldError))
                .collect(Collectors.joining(", "));
        ErrorCode error = ErrorCode.INVALID_REQUEST;
        return ResponseEntity.status(error.getHttpStatus())
                .body(new ApiError(error.getHttpStatus().value(), error.getCode(), msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex) {
        log.error("Unhandled exception", ex);
        ErrorCode error = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(error.getHttpStatus())
                .body(new ApiError(error.getHttpStatus().value(), error.getCode(), error.getDefaultMessage()));
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
