package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.RegistroIdempotencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegistroIdempotenciaRepository extends JpaRepository<RegistroIdempotencia, Long> {
    Optional<RegistroIdempotencia> findByAmbitoAndClave(String ambito, String clave);
}

