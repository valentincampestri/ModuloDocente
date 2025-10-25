package com.campusconnect.portaldocente.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Enumeracion de codigos de error estandarizados para el modulo Docentes.
 */
public enum ErrorCode {
    FORBIDDEN_ROLE(HttpStatus.FORBIDDEN, "FORBIDDEN_ROLE", "No tiene permisos para esta accion."),
    COURSE_FORBIDDEN(HttpStatus.FORBIDDEN, "COURSE_FORBIDDEN", "El docente no esta asignado al curso."),
    TEACHER_NOT_FOUND(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND", "Usuario no encontrado."),
    COURSE_NOT_FOUND(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "Curso no encontrado."),
    ATTENDANCE_NOT_FOUND(HttpStatus.NOT_FOUND, "ATTENDANCE_NOT_FOUND", "Registro de asistencia no encontrado."),
    ATTENDANCE_TOO_EARLY(HttpStatus.CONFLICT, "ATTENDANCE_TOO_EARLY", "No se puede cargar asistencia antes de la clase."),
    ATTENDANCE_DAY_MISMATCH(HttpStatus.UNPROCESSABLE_ENTITY, "ATTENDANCE_DAY_MISMATCH", "La fecha no coincide con el dia del curso."),
    ATTENDANCE_INVALID_STATE(HttpStatus.UNPROCESSABLE_ENTITY, "ATTENDANCE_INVALID_STATE", "Estado de asistencia invalido."),
    GRADE_INVALID_VALUE(HttpStatus.UNPROCESSABLE_ENTITY, "GRADE_INVALID_VALUE", "La nota debe ser 0..10, 'AUSENTE' o null."),
    PUBLISH_ALREADY_DONE(HttpStatus.CONFLICT, "PUBLISH_ALREADY_DONE", "La evaluacion ya fue publicada."),
    ACTA_WINDOW_NOT_OPEN(HttpStatus.CONFLICT, "ACTA_WINDOW_NOT_OPEN", "El acta aun no esta disponible para cierre."),
    ACTA_WINDOW_CLOSED(HttpStatus.CONFLICT, "ACTA_WINDOW_CLOSED", "El acta esta cerrada."),
    RECUP_INVALID_TARGET(HttpStatus.UNPROCESSABLE_ENTITY, "RECUP_INVALID_TARGET", "Recuperatorio invalido para la evaluacion objetivo."),
    RECUP_NOTE_REQUIRED(HttpStatus.UNPROCESSABLE_ENTITY, "RECUP_NOTE_REQUIRED", "La nota del recuperatorio es requerida."),
    INELIGIBLE_FOR_FINAL(HttpStatus.CONFLICT, "INELIGIBLE_FOR_FINAL", "El alumno no esta habilitado para final."),
    PROMOTED_NO_FINAL(HttpStatus.CONFLICT, "PROMOTED_NO_FINAL", "El alumno promovido no debe rendir final."),
    MISSING_PREREQS(HttpStatus.UNPROCESSABLE_ENTITY, "MISSING_PREREQS", "Correlativas pendientes."),
    IDEMPOTENCY_KEY_REQUIRED(HttpStatus.BAD_REQUEST, "IDEMPOTENCY_KEY_REQUIRED", "Se requiere Idempotency-Key."),
    IDEMPOTENCY_REPLAY(HttpStatus.OK, "IDEMPOTENCY_REPLAY", "Reintento idempotente."),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Solicitud invalida."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Recurso no encontrado."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Error interno.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String code, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
