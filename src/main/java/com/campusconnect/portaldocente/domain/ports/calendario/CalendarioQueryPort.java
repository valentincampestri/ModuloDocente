package com.campusconnect.portaldocente.domain.ports.calendario;

import java.time.LocalDate;

public interface CalendarioQueryPort {
    boolean existsByCursoId(Long cursoId);
    boolean existsByCursoIdAndFecha(Long cursoId, LocalDate fecha);
}
