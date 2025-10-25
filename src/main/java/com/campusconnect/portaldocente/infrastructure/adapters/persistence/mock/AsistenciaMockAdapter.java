package com.campusconnect.portaldocente.infrastructure.adapters.persistence.mock;

import com.campusconnect.portaldocente.domain.model.ItemAsistencia;
import com.campusconnect.portaldocente.domain.model.RegistroAsistencia;
import com.campusconnect.portaldocente.domain.ports.asistencia.AsistenciaCommandPort;
import com.campusconnect.portaldocente.domain.ports.asistencia.AsistenciaQueryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
public class AsistenciaMockAdapter implements AsistenciaQueryPort, AsistenciaCommandPort {

    private final Map<Long, RegistroAsistencia> registros = new HashMap<>();
    private final Map<Long, ItemAsistencia> items = new HashMap<>();

    private final AtomicLong seqRegistro = new AtomicLong(1);
    private final AtomicLong seqItem = new AtomicLong(1);

    @Override
    public Optional<RegistroAsistencia> findByCursoIdAndFecha(Long cursoId, LocalDate fecha) {
        return registros.values().stream()
                .filter(r -> Objects.equals(r.getCursoId(), cursoId) && Objects.equals(r.getFecha(), fecha))
                .findFirst();
    }

    @Override
    public List<ItemAsistencia> findItemsByRegistroId(Long registroAsistenciaId) {
        return items.values().stream()
                .filter(i -> Objects.equals(i.getRegistroAsistenciaId(), registroAsistenciaId))
                .sorted(Comparator.comparing(ItemAsistencia::getId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ItemAsistencia> findItemByRegistroIdAndAlumnoId(Long registroAsistenciaId, Long alumnoId) {
        return items.values().stream()
                .filter(i -> Objects.equals(i.getRegistroAsistenciaId(), registroAsistenciaId)
                        && Objects.equals(i.getAlumnoId(), alumnoId))
                .findFirst();
    }

    @Override
    public RegistroAsistencia save(RegistroAsistencia registro) {
        if (registro.getId() == null) {
            registro.setId(seqRegistro.getAndIncrement());
        }
        registros.put(registro.getId(), registro);
        return registro;
    }

    @Override
    public ItemAsistencia saveItem(ItemAsistencia item) {
        if (item.getId() == null) {
            item.setId(seqItem.getAndIncrement());
        }
        items.put(item.getId(), item);
        return item;
    }
}
