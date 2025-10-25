package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AdminDecisionRequest;
import com.campusconnect.portaldocente.application.dto.ProposalCreateRequest;
import com.campusconnect.portaldocente.application.dto.ProposalDto;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import java.util.Map;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.EstadoPropuesta;
import com.campusconnect.portaldocente.domain.model.PropuestaDictado;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.PropuestaDictadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProposalService {

    private static final Logger log = LoggerFactory.getLogger(ProposalService.class);

    private final TeacherContext teacherContext;
    private final PropuestaDictadoRepository propuestaRepository;
    private final DomainEventPublisher eventPublisher;
    private final ZoneId zoneId;

    public ProposalService(TeacherContext teacherContext,
                           PropuestaDictadoRepository propuestaRepository,
                           DomainEventPublisher eventPublisher,
                           com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties properties) {
        this.teacherContext = teacherContext;
        this.propuestaRepository = propuestaRepository;
        this.eventPublisher = eventPublisher;
        this.zoneId = ZoneId.of(properties.getTimeZone());
    }

    @Transactional(readOnly = true)
    public List<ProposalDto> getMyProposals() {
        Long teacherId = teacherContext.requireTeacherId();
        return propuestaRepository.findByDocenteId(teacherId).stream()
                .sorted((a, b) -> a.getCreadaEn().compareTo(b.getCreadaEn()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProposalDto createProposal(ProposalCreateRequest request) {
        String correlationId = MDC.get("X-Correlation-Id");
        log.info("[START] createProposal - subjectId={}, correlationId={}", request.subjectId(), correlationId);
        
        Long teacherId = teacherContext.requireTeacherId();
        PropuestaDictado propuesta = new PropuestaDictado();
        propuesta.setDocenteId(teacherId);
        propuesta.setMateriaId(request.subjectId());
        propuesta.setEstado(EstadoPropuesta.PENDIENTE);
        propuesta.setCreadaEn(LocalDateTime.now());
        try {
            propuesta = propuestaRepository.save(propuesta);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Ya existe una propuesta para la materia " + request.subjectId(), e);
        }
        publishProposalCreated(propuesta);
        
        log.info("[END] createProposal - proposalId={}, subjectId={}, correlationId={}", 
                propuesta.getId(), request.subjectId(), correlationId);
        
        return toDto(propuesta);
    }

 /**
+     * Docente borra su propia propuesta si está PENDIENTE.
+     */
    @Transactional
   public void deleteMyPendingProposalBySubject(Long subjectId) {
        if (subjectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId es obligatorio.");
        }
        Long teacherId = teacherContext.requireTeacherId();
        PropuestaDictado p = propuestaRepository
                .findByDocenteIdAndMateriaIdAndEstado(teacherId, subjectId, EstadoPropuesta.PENDIENTE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No hay propuesta PENDIENTE para el docente actual y ese subjectId."));

        propuestaRepository.delete(p);
    }

    /**
     * Administrativo aprueba/rechaza una propuesta PENDIENTE por docente+materia.
     */
    @Transactional
    public ProposalDto adminDecide(AdminDecisionRequest req) {
        if (req == null || req.docenteId() == null || req.subjectId() == null || req.decision() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "docenteId, materiaId y decision son obligatorios.");
        }

        PropuestaDictado p = propuestaRepository.findByDocenteIdAndMateriaIdAndEstado(
                req.docenteId(), req.subjectId(), EstadoPropuesta.PENDIENTE
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No hay propuesta PENDIENTE para ese docente y materia."));

        EstadoPropuesta destino = parseDecision(req.decision());
        p.setEstado(destino);
        p.setDecididaEn(LocalDateTime.now());
        PropuestaDictado saved = propuestaRepository.save(p);
        return toDto(saved);
    }

    private ProposalDto toDto(PropuestaDictado propuesta) {
        return new ProposalDto(propuesta.getId(), propuesta.getMateriaId(), 
                propuesta.getEstado(), propuesta.getCreadaEn(), propuesta.getDecididaEn());
    }
    
    private EstadoPropuesta parseDecision(String raw) {
        String v = raw.trim().toUpperCase();
        return switch (v) {
            case "APROBADA" -> EstadoPropuesta.APROBADA;
            case "RECHAZADA" -> EstadoPropuesta.RECHAZADA;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "decision debe ser APROBADA o RECHAZADA.");
        };
    }




    private void publishProposalCreated(PropuestaDictado propuesta) {
        ProposalCreatedEvent event = new ProposalCreatedEvent(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(zoneId),
                propuesta.getId(),
                propuesta.getDocenteId(),
                propuesta.getMateriaId()
        );
        String correlationId = MDC.get("X-Correlation-Id");
        EventEnvelope<ProposalCreatedEvent> envelope = EventEnvelope.of(
                "teacher.proposal.created",
                "teachers-portal",
                "1.0",
                event,
                correlationId,
                Map.of("proposalId", propuesta.getId(), "teacherId", propuesta.getDocenteId())
        );
        eventPublisher.publish(envelope);
    }

    @Transactional
    public ProposalDto adminDecideById(Long proposalId, String rawDecision) {
        if (proposalId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "proposalId es obligatorio.");
        }
        if (rawDecision == null || rawDecision.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "decision es obligatoria (APROBADO o RECHAZADA).");
        }

        PropuestaDictado p = propuestaRepository.findById(proposalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Propuesta no encontrada."));

        if (p.getEstado() != EstadoPropuesta.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La propuesta ya fue decidida (estado actual: " + p.getEstado() + ").");
        }

        EstadoPropuesta destino = parseDecisionStrict(rawDecision);
        p.setEstado(destino);
        p.setDecididaEn(LocalDateTime.now());

        return toDto(propuestaRepository.save(p));
    }

    private EstadoPropuesta parseDecisionStrict(String raw) {
        String v = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("APROBADO".equals(v)) return EstadoPropuesta.APROBADA;
        if ("RECHAZADA".equals(v)) return EstadoPropuesta.RECHAZADA;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "decision debe ser APROBADO o RECHAZADA.");
    }


    private record ProposalCreatedEvent(String eventId,
                                         OffsetDateTime occurredAt,
                                         Long proposalId,
                                         Long teacherId,
                                         Long subjectId) {
    }
}
