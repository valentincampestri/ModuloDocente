package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AvailabilityBlockDto;
import com.campusconnect.portaldocente.application.dto.AvailabilityUpsertRequest;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.BloqueDisponibilidad;
import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.BloqueDisponibilidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final TeacherContext teacherContext;
    private final BloqueDisponibilidadRepository disponibilidadRepository;

    public AvailabilityService(TeacherContext teacherContext,
                               BloqueDisponibilidadRepository disponibilidadRepository) {
        this.teacherContext = teacherContext;
        this.disponibilidadRepository = disponibilidadRepository;
    }

    @Transactional(readOnly = true)
    public List<AvailabilityBlockDto> getAvailability() {
        Long teacherId = teacherContext.requireTeacherId();
        return disponibilidadRepository.findByDocenteId(teacherId).stream()
                .map(block -> new AvailabilityBlockDto(
                        block.getDiaSemana(),
                        block.getTurno(),
                        block.getModalidad(),
                        block.getSedes()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void replaceAvailability(AvailabilityUpsertRequest request) {
        Long teacherId = teacherContext.requireTeacherId();
        
        if (request.blocks().isEmpty()) {
            throw new PortalDocenteException(ErrorCode.INVALID_REQUEST, 
                "Debe proporcionar al menos un bloque de disponibilidad");
        }
        
        // Validar datos antes de eliminar (fail-fast)
        validateBlocks(request.blocks(), teacherId);
        
        // Eliminar solo bloques del docente específico
        disponibilidadRepository.deleteByDocenteId(teacherId);

        for (AvailabilityUpsertRequest.AvailabilityInputDto input : request.blocks()) {
            BloqueDisponibilidad block = buildBlock(teacherId, input);
            disponibilidadRepository.save(block);
        }
    }
    
    private void validateBlocks(List<AvailabilityUpsertRequest.AvailabilityInputDto> blocks, Long teacherId) {
        Set<String> uniqueness = new HashSet<>();
        
        for (AvailabilityUpsertRequest.AvailabilityInputDto input : blocks) {
            String day = input.dayOfWeek().toUpperCase(Locale.ROOT);
            String key = day + "-" + input.shift() + "-" + input.modality();
            
            if (!uniqueness.add(key)) {
                throw new PortalDocenteException(ErrorCode.INVALID_REQUEST, 
                    "Bloque duplicado: día=" + day + ", turno=" + input.shift() + ", modalidad=" + input.modality());
            }
            
            if (input.modality() == Modalidad.PRESENCIAL) {
                List<String> campuses = input.campuses();
                if (campuses == null || campuses.isEmpty()) {
                    throw new PortalDocenteException(ErrorCode.INVALID_REQUEST, 
                        "Debe indicar al menos una sede para modalidad presencial");
                }
            }
        }
    }
    
    private BloqueDisponibilidad buildBlock(Long teacherId, AvailabilityUpsertRequest.AvailabilityInputDto input) {
        BloqueDisponibilidad block = new BloqueDisponibilidad();
        block.setDocenteId(teacherId);
        block.setDiaSemana(input.dayOfWeek().toUpperCase(Locale.ROOT));
        block.setTurno(input.shift());
        block.setModalidad(input.modality());
        block.setSedes(input.modality() == Modalidad.PRESENCIAL ? input.campuses() : List.of());
        return block;
    }
}
