package com.campusconnect.portaldocente.infrastructure.adapters.persistence.mock;

import com.campusconnect.portaldocente.domain.ports.calendario.CalendarioQueryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Component
public class CalendarioMockAdapter implements CalendarioQueryPort {

    private final Map<Long, Set<LocalDate>> calendario = new HashMap<>();

    @Override
    public boolean existsByCursoId(Long cursoId) {
        return calendario.containsKey(cursoId) && !calendario.get(cursoId).isEmpty();
    }

    @Override
    public boolean existsByCursoIdAndFecha(Long cursoId, LocalDate fecha) {
        return calendario.getOrDefault(cursoId, Collections.emptySet()).contains(fecha);
    }

    // Métodos utilitarios para sembrar datos mock (opcional)
    public void addFecha(Long cursoId, LocalDate fecha) {
        calendario.computeIfAbsent(cursoId, k -> new HashSet<>()).add(fecha);
    }
}
