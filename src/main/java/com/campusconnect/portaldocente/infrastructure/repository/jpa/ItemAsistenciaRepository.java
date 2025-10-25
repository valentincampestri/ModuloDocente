package com.campusconnect.portaldocente.infrastructure.repository.jpa;


import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.portaldocente.domain.model.ItemAsistencia;

import java.util.List;
import java.util.Optional;

public interface ItemAsistenciaRepository extends JpaRepository<ItemAsistencia, Long> {
    List<ItemAsistencia> findByRegistroAsistenciaId(Long registroAsistenciaId);
    Optional<ItemAsistencia> findByRegistroAsistenciaIdAndAlumnoId(Long registroAsistenciaId, Long alumnoId);
    
    List<ItemAsistencia> findByRegistroAsistenciaIdIn(List<Long> registroAsistenciaIds);
}
