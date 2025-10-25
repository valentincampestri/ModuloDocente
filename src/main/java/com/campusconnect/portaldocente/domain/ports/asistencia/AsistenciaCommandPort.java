package com.campusconnect.portaldocente.domain.ports.asistencia;

import com.campusconnect.portaldocente.domain.model.ItemAsistencia;
import com.campusconnect.portaldocente.domain.model.RegistroAsistencia;

public interface AsistenciaCommandPort {
    RegistroAsistencia save(RegistroAsistencia registro);
    ItemAsistencia saveItem(ItemAsistencia item);
}
