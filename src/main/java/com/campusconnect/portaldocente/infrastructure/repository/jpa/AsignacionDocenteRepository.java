package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.RolDocente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignacionDocenteRepository extends JpaRepository<AsignacionDocente, Long> {
    Optional<AsignacionDocente> findByCursoIdAndDocenteId(Long cursoId, Long docenteId);
    List<AsignacionDocente> findByDocenteId(Long docenteId);
    List<AsignacionDocente> findByDocenteIdAndRol(Long docenteId, RolDocente rol);
}

