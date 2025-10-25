package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.CalendarEventDto;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.Curso;
import com.campusconnect.portaldocente.domain.model.FechaClaseCalendario;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.AsignacionDocenteRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.FechaClaseCalendarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalendarService {

    private final TeacherContext teacherContext;
    private final AsignacionDocenteRepository asignacionRepository;
    private final FechaClaseCalendarioRepository calendarioRepository;
    private final ZoneId zoneId;

    public CalendarService(TeacherContext teacherContext,
                           AsignacionDocenteRepository asignacionRepository,
                           FechaClaseCalendarioRepository calendarioRepository,
                           PortalDocenteProperties properties) {
        this.teacherContext = teacherContext;
        this.asignacionRepository = asignacionRepository;
        this.calendarioRepository = calendarioRepository;
        this.zoneId = ZoneId.of(properties.getTimeZone());
    }

    @Transactional(readOnly = true)
    public List<CalendarEventDto> getCalendar(LocalDate from, LocalDate to) {
        Long teacherId = teacherContext.requireTeacherId();
        LocalDate start = from != null ? from : LocalDate.now().minusDays(7);
        LocalDate end = to != null ? to : LocalDate.now().plusDays(30);
        List<CalendarEventDto> events = new ArrayList<>();
        for (AsignacionDocente asignacion : asignacionRepository.findByDocenteId(teacherId)) {
            Curso curso = asignacion.getCurso();
            List<FechaClaseCalendario> clases = calendarioRepository.findByCursoIdAndFechaBetween(curso.getCursoId(), start, end);
            for (FechaClaseCalendario clase : clases) {
                events.add(buildEvent(curso, clase));
            }
        }
        return events;
    }
    
    private CalendarEventDto buildEvent(Curso curso, FechaClaseCalendario clase) {
        OffsetDateTime startAt = clase.getFecha().atTime(LocalTime.of(8, 0)).atZone(zoneId).toOffsetDateTime();
        OffsetDateTime endAt = startAt.plusHours(2);
        return new CalendarEventDto(
                "CLASE",
                curso.getMateria() + " - " + curso.getComision(),
                startAt,
                endAt,
                null,
                curso.getCampus()
        );
    }
}
