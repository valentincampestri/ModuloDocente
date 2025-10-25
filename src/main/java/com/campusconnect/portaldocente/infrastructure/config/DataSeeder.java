package com.campusconnect.portaldocente.infrastructure.config;

import com.campusconnect.portaldocente.domain.model.*;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DocenteRepository docenteRepository;
    private final CursoRepository cursoRepository;
    private final AsignacionDocenteRepository asignacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final FechaClaseCalendarioRepository calendarioRepository;
    private final TeacherNotificationRepository notificationRepository;

    public DataSeeder(DocenteRepository docenteRepository,
                      CursoRepository cursoRepository,
                      AsignacionDocenteRepository asignacionRepository,
                      InscripcionRepository inscripcionRepository,
                      EvaluacionRepository evaluacionRepository,
                      FechaClaseCalendarioRepository calendarioRepository,
                      TeacherNotificationRepository notificationRepository) {
        this.docenteRepository = docenteRepository;
        this.cursoRepository = cursoRepository;
        this.asignacionRepository = asignacionRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.evaluacionRepository = evaluacionRepository;
        this.calendarioRepository = calendarioRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (docenteRepository.count() > 0) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setDocenteId(1000L);
        usuario.setEmail("usuario@campusconnect.edu");
        usuario.setNombre("Ada Lovelace");
        usuario.setActivo(true);
        docenteRepository.save(usuario);

        Curso curso = new Curso();
        curso.setCursoId(2000L);
        curso.setMateriaId(500L);
        curso.setMateria("Programacin Avanzada");
        curso.setComision("A");
        curso.setModalidad(Modalidad.PRESENCIAL);
        curso.setCampus("Campus Central");
        curso.setAula("Aula 101");
        curso.setPeriodo("2025Q1");
        curso.setDiaSemana("LUNES");
        curso.setTurno(Turno.MANIANA);
        curso.setPromocionable(true);
        cursoRepository.save(curso);

        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setCursoId(curso.getCursoId());
        asignacion.setDocenteId(usuario.getUserId());
        asignacion.setRol(RolDocente.TITULAR);
        asignacionRepository.save(asignacion);

        inscripcionRepository.saveAll(List.of(
                buildInscripcion(curso.getCursoId(), 3001L, "Juan Prez"),
                buildInscripcion(curso.getCursoId(), 3002L, "Mara Garca")
        ));

        Evaluacion parcial1 = buildEvaluacion(curso, TipoEvaluacion.PARCIAL_1, LocalDate.now().minusDays(20));
        Evaluacion parcial2 = buildEvaluacion(curso, TipoEvaluacion.PARCIAL_2, LocalDate.now().minusDays(5));
        Evaluacion finalEval = buildEvaluacion(curso, TipoEvaluacion.FINAL, LocalDate.now().plusDays(20));
        evaluacionRepository.saveAll(List.of(parcial1, parcial2, finalEval));

        calendarioRepository.saveAll(List.of(
                buildClase(curso, LocalDate.now().minusWeeks(1)),
                buildClase(curso, LocalDate.now()),
                buildClase(curso, LocalDate.now().plusWeeks(1))
        ));

        TeacherNotification notification = new TeacherNotification();
        notification.setTeacherId(usuario.getUserId());
        notification.setTitle("Acta pendiente");
        notification.setMessage("Record cerrar el acta de Programacin Avanzada.");
        notification.setLink("/teaching/courses/2000/acts:preview");
        notification.setRead(false);
        notification.setCreatedAt(OffsetDateTime.now().minusDays(1));
        notificationRepository.save(notification);
    }

    private Inscripcion buildInscripcion(Long cursoId, Long alumnoId, String nombre) {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setCursoId(cursoId);
        inscripcion.setInscriptoId(alumnoId);
        inscripcion.setNombre(nombre);
        inscripcion.setEstado(EstadoInscripcion.REGULAR);
        return inscripcion;
    }

    private Evaluacion buildEvaluacion(Curso curso, TipoEvaluacion tipo, LocalDate fecha) {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setCursoId(curso.getCursoId());
        evaluacion.setTipo(tipo);
        evaluacion.setFecha(fecha);
        return evaluacion;
    }

    private FechaClaseCalendario buildClase(Curso curso, LocalDate fecha) {
        FechaClaseCalendario clase = new FechaClaseCalendario();
        clase.setCursoId(curso.getCursoId());
        clase.setFecha(fecha);
        return clase;
    }
}

