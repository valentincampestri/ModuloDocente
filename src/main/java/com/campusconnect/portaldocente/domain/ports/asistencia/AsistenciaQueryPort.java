package com.campusconnect.portaldocente.domain.ports.asistencia;

import com.campusconnect.portaldocente.domain.model.ItemAsistencia;
import com.campusconnect.portaldocente.domain.model.RegistroAsistencia;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AsistenciaQueryPort {
    Optional<RegistroAsistencia> findByCursoIdAndFecha(Long cursoId, LocalDate fecha);
    List<ItemAsistencia> findItemsByRegistroId(Long registroAsistenciaId);
    Optional<ItemAsistencia> findItemByRegistroIdAndAlumnoId(Long registroAsistenciaId, Long alumnoId);
}
