package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.Acta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActaRepository extends JpaRepository<Acta, Long> {
    Optional<Acta> findByCursoId(Long cursoId);
    Optional<Acta> findByCursoIdAndPeriodo(Long cursoId, String periodo);
    List<Acta> findByCursoIdIn(Iterable<Long> cursoIds);
}

