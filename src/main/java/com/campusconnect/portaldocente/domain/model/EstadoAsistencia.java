package com.campusconnect.portaldocente.domain.model;

/**
 * Estado de asistencia por alumno en un registro.
 */
public enum EstadoAsistencia {
    PRESENTE("P"),
    AUSENTE("A"),
    MEDIA_FALTA("M");

    private final String codigo;

    EstadoAsistencia(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static EstadoAsistencia fromCodigo(String codigo) {
        for (EstadoAsistencia value : values()) {
            if (value.codigo.equalsIgnoreCase(codigo)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Estado de asistencia desconocido: " + codigo);
    }
}
