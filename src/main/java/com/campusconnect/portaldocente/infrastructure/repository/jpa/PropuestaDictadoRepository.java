package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.EstadoPropuesta;
import com.campusconnect.portaldocente.domain.model.PropuestaDictado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PropuestaDictadoRepository extends JpaRepository<PropuestaDictado, Long> {
    List<PropuestaDictado> findByDocenteId(Long docenteId);

   // Para borrar: asegurar que la propuesta pertenece al docente autenticado
    Optional<PropuestaDictado> findByIdAndDocenteId(Long id, Long docenteId);

    // Para decidir: localizar propuesta PENDIENTE por docente + materia
    Optional<PropuestaDictado> findByDocenteIdAndMateriaIdAndEstado(
            Long docenteId, Long materiaId, EstadoPropuesta estado);
    
}

