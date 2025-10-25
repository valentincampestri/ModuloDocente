package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.RegistroAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegistroAsistenciaRepository extends JpaRepository<RegistroAsistencia, Long> {
    Optional<RegistroAsistencia> findByCursoIdAndFecha(Long cursoId, LocalDate fecha);
    List<RegistroAsistencia> findByCursoIdAndFechaBetween(Long cursoId, LocalDate from, LocalDate to);
    List<RegistroAsistencia> findByCursoId(Long cursoId);
}

