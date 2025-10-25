package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.BloqueDisponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BloqueDisponibilidadRepository extends JpaRepository<BloqueDisponibilidad, Long> {
    List<BloqueDisponibilidad> findByDocenteId(Long docenteId);
    
    void deleteByDocenteId(Long docenteId);
}

