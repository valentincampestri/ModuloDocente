package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {
    List<Calificacion> findByAssessmentId(Long assessmentId);
    Optional<Calificacion> findByAssessmentIdAndAlumnoId(Long assessmentId, Long alumnoId);
    List<Calificacion> findByAssessmentIdIn(Iterable<Long> assessmentIds);
    List<Calificacion> findByAssessmentIdIn(Collection<Long> assessmentIds);

}
