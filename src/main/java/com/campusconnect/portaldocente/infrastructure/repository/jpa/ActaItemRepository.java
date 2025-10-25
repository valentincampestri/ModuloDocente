package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.ActaItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActaItemRepository extends JpaRepository<ActaItem, Long> {
    List<ActaItem> findByActaId(Long actaId);
}

