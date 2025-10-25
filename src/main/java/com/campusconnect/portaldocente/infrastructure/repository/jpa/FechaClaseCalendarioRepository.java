package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.FechaClaseCalendario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FechaClaseCalendarioRepository extends JpaRepository<FechaClaseCalendario, Long> {
    boolean existsByCursoId(Long cursoId);
    boolean existsByCursoIdAndFecha(Long cursoId, LocalDate fecha);
    List<FechaClaseCalendario> findByCursoIdAndFechaBetween(Long cursoId, LocalDate from, LocalDate to);
}
