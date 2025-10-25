package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.*;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.*;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    private static final Logger log = LoggerFactory.getLogger(TeacherService.class);

    private final TeacherContext teacherContext;
    private final DocenteRepository docenteRepository;
    private final AsignacionDocenteRepository asignacionRepository;
    private final CursoRepository cursoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final CourseAccessService courseAccessService;

    public TeacherService(TeacherContext teacherContext,
                          DocenteRepository docenteRepository,
                          AsignacionDocenteRepository asignacionRepository,
                          CursoRepository cursoRepository,
                          InscripcionRepository inscripcionRepository,
                          CourseAccessService courseAccessService) {
        this.teacherContext = teacherContext;
        this.docenteRepository = docenteRepository;
        this.asignacionRepository = asignacionRepository;
        this.cursoRepository = cursoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.courseAccessService = courseAccessService;
    }

    // ---------------- PERFIL DOCENTE ----------------

    @Transactional(readOnly = true)
    public TeacherProfileDto getMyProfile() {
        Long teacherId = teacherContext.requireTeacherId();
        return docenteRepository.findById(teacherId)
                .map(docente -> new TeacherProfileDto(
                        docente.getUserId(),
                        docente.getEmail(),
                        docente.getNombre(),
                        docente.isActivo(),
                        docente.getRolUsuario()))
                .orElseThrow(() -> new PortalDocenteException(ErrorCode.TEACHER_NOT_FOUND));
    }

    // ---------------- MIS CURSOS BÁSICO ----------------

    @Transactional(readOnly = true)
    public List<TeacherCourseDto> getMyCourses(String periodFilter) {
        Long teacherId = teacherContext.requireTeacherId();
        return asignacionRepository.findByDocenteId(teacherId).stream()
                .filter(asignacion -> periodFilter == null || matchesPeriod(asignacion.getCurso(), periodFilter))
                .map(this::toCourseDto)
                .collect(Collectors.toList());
    }

    // ---------------- NUEVO: MIS CURSOS POR CUATRIMESTRE ----------------

    @Transactional(readOnly = true)
    public List<MyCoursesDto> getMyCoursesByTerm(String termOptional, boolean includePrevious) {
        Long teacherId = teacherContext.requireTeacherId();

        //  Determinar periodos a consultar (formato: "2025Q1", "2025Q2")
        List<String> periodos = resolvePeriodos(termOptional, includePrevious);
        log.debug("MyCourses IN -> teacherId={}, periodos={}", teacherId, periodos);

        //  Roles docentes válidos
        EnumSet<RolCurso> rolesDocentes = EnumSet.of(RolCurso.TITULAR, RolCurso.AUXILIAR);

        // Contar alumnos (ALUMNO) con estado ACTIVA y/o REGULAR
        var estadosValidos = EnumSet.of(EstadoInscripcion.ACTIVA, EstadoInscripcion.REGULAR);

        // Cursos donde el docente está activo
        List<Long> courseIds = inscripcionRepository.findDistinctCursoIdsForTeacherInPeriods(
                teacherId, rolesDocentes, EstadoInscripcion.ACTIVA, periodos);

        if (courseIds.isEmpty()) {
            log.debug("MyCourses OUT -> sin cursos para teacherId={}", teacherId);
            return List.of();
        }

        //  Obtener info de cursos
        Map<Long, Curso> cursos = cursoRepository.findAllById(courseIds).stream()
                .collect(Collectors.toMap(Curso::getCursoId, Function.identity()));

        //  Contar alumnos regulares
        Map<Long, Long> alumnosCount = new HashMap<>();
        for (Object[] row : inscripcionRepository.countAlumnosByCursoIds(courseIds, estadosValidos)) {
            Long cId = (Long) row[0];
            Long cnt = (Long) row[1];
            alumnosCount.put(cId, cnt);
        }

        //  Docentes por curso
        List<Inscripcion> docentes = inscripcionRepository.findDocentesActivosByCursoIds(courseIds, rolesDocentes);
        Map<Long, List<MyCoursesDto.DocenteDto>> docentesByCurso = docentes.stream()
                .collect(Collectors.groupingBy(
                        Inscripcion::getCursoId,
                        Collectors.mapping(i -> new MyCoursesDto.DocenteDto(
                                i.getInscriptoId(), i.getNombre(), i.getRolCurso().name()), Collectors.toList())
                ));



        // 7️ Armar DTO final
        return courseIds.stream()
                .map(cid -> {
                    Curso c = cursos.get(cid);
                    if (c == null) return null;
                    return new MyCoursesDto(
                            c.getCursoId(),
                            c.getMateria(),
                            c.getComision(),
                            c.getPeriodo(),
                            c.getModalidad(),
                            c.getCampus(),
                            c.getAula(),
                            c.getDiaSemana(),
                            c.getTurno(),
                            alumnosCount.getOrDefault(cid, 0L),
                            docentesByCurso.getOrDefault(cid, List.of())
                    );
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(MyCoursesDto::periodo).reversed())
                .collect(Collectors.toList());
    }

    // ---------------- DETALLE DE CURSO ----------------

    @Transactional(readOnly = true)
    public CourseDetailDto getCourseDetail(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        AsignacionDocente asignacion = courseAccessService.requireAssignment(teacherId, courseId);
        Curso curso = asignacion.getCurso();
        return new CourseDetailDto(
                curso.getCursoId(),
                curso.getMateriaId(),
                curso.getMateria(),
                curso.getComision(),
                curso.getCampus(),
                curso.getAula(),
                curso.getPeriodo(),
                curso.getDiaSemana(),
                curso.getTurno(),
                curso.getModalidad(),
                curso.isPromocionable()
        );
    }

    // ---------------- LISTA DE INSCRIPTOS ----------------

    @Transactional(readOnly = true)
    public List<RosterItemDto> getCourseRoster(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignment(teacherId, courseId);
        return inscripcionRepository.findByCursoId(courseId).stream()
                .map(this::toRosterItemDto)
                .collect(Collectors.toList());
    }

    // ---------------- HELPERS ----------------

    private TeacherCourseDto toCourseDto(AsignacionDocente asignacion) {
        Curso curso = asignacion.getCurso();
        if (curso == null) {
            curso = cursoRepository.findById(asignacion.getCursoId())
                    .orElseThrow(() -> new PortalDocenteException(ErrorCode.COURSE_NOT_FOUND));
        }
        return new TeacherCourseDto(
                curso.getCursoId(),
                curso.getMateriaId(),
                curso.getMateria(),
                curso.getComision(),
                curso.getCampus(),
                curso.getAula(),
                curso.getPeriodo(),
                curso.getDiaSemana(),
                curso.getTurno(),
                asignacion.getRol()
        );
    }

    private boolean matchesPeriod(Curso curso, String periodFilter) {
        if (curso == null) return false;
        if (periodFilter == null) return true;
        return Objects.equals(normalize(curso.getPeriodo()), normalize(periodFilter));
    }

    private RosterItemDto toRosterItemDto(Inscripcion inscripcion) {
        return new RosterItemDto(inscripcion.getInscriptoId(), 
                inscripcion.getNombre(), inscripcion.getEstado());
    }
    
    private String normalize(String value) {
        return value == null ? null : value.toUpperCase(Locale.ROOT).replace(" ", "");
    }

    // ---------------- Lógica de periodos: formato "2025Q1" ----------------

    private List<String> resolvePeriodos(String termOptional, boolean includePrevious) {
        if (termOptional != null && !termOptional.isBlank()) {
            String norm = normalize(termOptional.trim());
            if (includePrevious) return List.of(norm, previousTerm(norm));
            return List.of(norm);
        }
        String current = currentTerm(LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires")));
        return List.of(current, previousTerm(current));
    }

    private String currentTerm(LocalDate date) {
        int y = date.getYear();
        int m = date.getMonthValue();
        if (m >= 3 && m <= 7) return y + "Q1";  // 1er cuatrimestre
        if (m >= 8 && m <= 12) return y + "Q2"; // 2do cuatrimestre
        return (y - 1) + "Q2";                  // Ene-Feb: 2° del año anterior
    }

    private String previousTerm(String term) {
        String[] parts = term.split("Q");
        int y = Integer.parseInt(parts[0]);
        int q = Integer.parseInt(parts[1]);
        if (q == 2) return y + "Q1";
        return (y - 1) + "Q2";
    }
}
