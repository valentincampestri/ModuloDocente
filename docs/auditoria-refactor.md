# Auditoría Post-Refactor - Portal Docente

**Fecha**: 2025-10-19  
**Estado**: Refactor hexagonal light completado, aplicación funcional  
**Objetivo**: Identificar mejoras, duplicaciones y optimizaciones sin romper funcionalidad

---

## 📋 Resumen Ejecutivo

### ✅ Logros del Refactor
- Estructura hexagonal implementada (application, domain, infrastructure)
- Repositories consolidados en `infrastructure/repository/jpa/`
- Event publishers unificados con EventEnvelope
- 6 puertos declarados para integraciones futuras
- Código obsoleto eliminado (dtoDepr, jwtDepr, DomainEventPublisherDEPR)
- Compilación exitosa, aplicación levanta en puerto 8080

### ⚠️ Áreas de Mejora Identificadas
1. **Críticas** (11): Afectan consistencia, performance o seguridad
2. **Importantes** (8): Mejoran mantenibilidad y testabilidad
3. **Deseables** (15): Nice-to-have, refactors incrementales

---

## 🔴 Hallazgos Críticos (Prioridad ALTA)

### HC-01: Entidades Outbox Duplicadas
**Ubicación**: 
- `domain/model/DomainEventLog.java` (tabla: `domain_event_log`)
- `domain/model/EventoOutbox.java` (tabla: `evento_outbox`)

**Problema**: Dos tablas/entidades para mismo propósito (log de eventos)

**Impacto**: 
- Confusión sobre cuál usar
- Posible inconsistencia de datos
- Migrations duplicadas

**Solución**:
1. Decisión: usar `DomainEventLog` (ya integrado con MockDomainEventPublisher)
2. Crear migration para migrar datos de `evento_outbox` → `domain_event_log`
3. Deprecar/eliminar `EventoOutbox` entity
4. Actualizar flyway scripts

**Referencias**: 
- Usado por: `MockDomainEventPublisher` (usa DomainEventLog)
- No usado: `EventoOutbox` (sin referencias en código)

---

### HC-02: Publicación de Eventos sin Batch
**Ubicación**: 
- `AttendanceService.upsertAttendance()`
- `GradeService.publishGrades()`

**Problema**: Se publican eventos individualmente en loop (1 evento por alumno)

**Impacto**: 
- Si hay 50 alumnos: 50 llamadas a RabbitMQ
- Performance degradada
- Mayor latencia en endpoints

**Escenario**:
```java
// Actual (BAD):
for (Calificacion cal : calificaciones) {
    publishGradeEvent(cal); // N eventos individuales
}

// Ideal (GOOD):
publishGradesEvent(calificaciones); // 1 evento con array
```

**Solución**:
1. Modificar payloads para aceptar arrays:
   - `GradePublishedEvent` → `GradesPublishedEvent` (List<GradeData>)
   - `AttendanceEventPayload` → `AttendanceRecordPublishedEvent` (List<AttendanceItem>)
2. Publicar 1 evento por operación (no por item)
3. Backward compatibility: soportar ambos formatos en consumidores

---

### HC-03: Inconsistencia de Estado en Publicación
**Ubicación**: `GradeService.publishGrades()`

**Problema**: 
```java
@Transactional
public GradesPublishResponse publishGrades(...) {
    evaluacion.setEstado("PUBLISHED"); // Estado cambiado
    evaluacionRepository.save(evaluacion);
    
    for (Calificacion cal : cals) {
        publishGradeEvent(cal); // Si falla acá, estado ya cambió
    }
}
```

Si falla publicación de evento #25 de 50:
- Base de datos: PUBLISHED ✓
- Eventos: Solo 24 publicados ✗
- **Estado inconsistente**

**Solución**:
1. **Opción A (Outbox Pattern)**: Guardar eventos en DB primero, publicar async
2. **Opción B (Rollback)**: Si falla evento, lanzar exception y rollback transaction
3. **Opción C (Eventual consistency)**: Publicar antes de cambiar estado, retry si falla

Recomendado: **Opción A** (Outbox Pattern completo)

---

### HC-04: Duplicación de Lógica en ActaService
**Ubicación**: 
- `ActaService.previewAct()`
- `ActaService.confirmAct()`

**Problema**: Misma lógica (calcular notas finales + asistencia + estado) duplicada

**Impacto**:
- Cambio en reglas de negocio requiere modificar 2 lugares
- Riesgo de inconsistencia entre preview y acta final
- Violación de DRY

**Solución**:
```java
// Extraer método común
private ActaCalculationResult calcularDatosActa(Long courseId) {
    // Lógica compartida
}

public ActaPreviewDto previewAct(Long courseId) {
    ActaCalculationResult result = calcularDatosActa(courseId);
    return mapToPreviewDto(result);
}

public ActaDto confirmAct(Long courseId) {
    ActaCalculationResult result = calcularDatosActa(courseId);
    persistActa(result); // Solo confirm persiste
    publishEvent(result);
    return mapToActaDto(result);
}
```

---

### HC-05: Operación Destructiva sin Transacción Explícita
**Ubicación**: `AvailabilityService.replaceAvailability()`

**Problema**:
```java
@Transactional
public void replaceAvailability(request) {
    disponibilidadRepository.deleteAll(
        disponibilidadRepository.findByDocenteId(teacherId)
    ); // DELETE ALL
    disponibilidadRepository.saveAll(nuevos); // INSERT
}
```

- Si falla INSERT después de DELETE: docente sin disponibilidad
- DELETE ALL sin WHERE en SQL directo es peligroso

**Solución**:
1. Cambiar a operación UPSERT por bloque
2. O: Usar `deleteByDocenteId()` (más seguro que deleteAll)
3. Agregar validación previa de datos
4. Considerar soft delete con auditoría

---

### HC-06: Validación Faltante de Solapamientos
**Ubicación**: `AvailabilityService.replaceAvailability()`

**Problema**: No valida si bloques horarios se solapan

**Ejemplo inválido permitido**:
```json
[
  {"day": "MONDAY", "start": "08:00", "end": "12:00"},
  {"day": "MONDAY", "start": "10:00", "end": "14:00"}  // SOLAPADO!
]
```

**Solución**:
```java
private void validateNoOverlaps(List<AvailabilityBlock> blocks) {
    Map<DayOfWeek, List<Block>> byDay = groupByDay(blocks);
    byDay.forEach((day, dayBlocks) -> {
        dayBlocks.sort(comparing(Block::start));
        for (int i = 0; i < dayBlocks.size() - 1; i++) {
            if (dayBlocks.get(i).end.isAfter(dayBlocks.get(i+1).start)) {
                throw new PortalDocenteException(
                    ErrorCode.INVALID_REQUEST, 
                    "Bloques solapados en " + day
                );
            }
        }
    });
}
```

---

### HC-07: Inconsistencia de Nomenclatura en DTOs
**Ubicación**: `application/dto/`

**Problema**:
- `CalificacionCursoDTO` (DTO en mayúsculas)
- `GradeDto` (Dto con solo D mayúscula)
- `UsuarioCreateDTO` (DTO en mayúsculas, no usado)
- `ItemAsistenciaDto` (español)
- `AttendanceItemDto` (inglés)

**Impacto**: 
- Confusión para desarrolladores
- Dificulta búsqueda en código
- Falta de estándar

**Solución**:
1. Estandarizar sufijo: **`Dto`** (solo D mayúscula)
2. Renombrar:
   - `CalificacionCursoDTO` → `CalificacionCursoDto` 
   - `UsuarioCreateDTO` → eliminar (no se usa)
3. Consolidar duplicados (español/inglés):
   - Decidir: todo español o todo inglés (consistencia)
   - `ItemAsistenciaDto` vs `AttendanceItemDto` → verificar si son duplicados

---

### HC-08: Reglas de Negocio Hardcodeadas
**Ubicación**: `ActaService` (cálculo de estado final)

**Problema**: Umbrales de promoción/regularidad hardcodeados en código

**Ejemplo presumido**:
```java
if (asistencia < 75.0) return EstadoInscripcion.LIBRE;
if (notaFinal >= 7.0) return EstadoInscripcion.PROMOCION;
// ...
```

**Impacto**:
- Cambio de reglas requiere redeploy
- No configurable por institución/materia
- Dificulta testing con diferentes escenarios

**Solución**:
```java
// En PortalDocenteProperties
@ConfigurationProperties(prefix = "portal.docente")
public class PortalDocenteProperties {
    private ActaRules actaRules = new ActaRules();
    
    public static class ActaRules {
        private double minAsistenciaRegular = 75.0;
        private double minNotaPromocion = 7.0;
        private double minNotaRegular = 4.0;
        // getters/setters
    }
}

// En application.yml
portal:
  docente:
    acta-rules:
      min-asistencia-regular: 75.0
      min-nota-promocion: 7.0
```

---

### HC-09: Falta de Idempotencia en Asistencia
**Ubicación**: `AttendanceService.upsertAttendance()`

**Problema**: Múltiples PUT idénticos publican eventos duplicados

**Escenario**:
```
PUT /courses/123/attendance/2025-01-15 (retry por timeout)
PUT /courses/123/attendance/2025-01-15 (mismo payload)
→ 2 eventos "course.attendance.published" para mismos alumnos
```

**Solución**:
1. Agregar `Idempotency-Key` header (como en GradeService.publish)
2. O: verificar si valores cambiaron antes de publicar evento
3. Usar `RegistroIdempotencia` para trackear operaciones

---

### HC-10: Sin Validación de Completitud en Actas
**Ubicación**: `ActaService.confirmAct()`

**Problema**: Permite cerrar acta con alumnos sin notas

**Escenario**:
- Curso con 50 alumnos
- Solo 45 tienen notas cargadas
- Docente cierra acta → 5 alumnos con nota NULL

**Solución**:
```java
public ActaDto confirmAct(Long courseId) {
    // ... calcular datos ...
    
    List<String> alumnosSinNota = items.stream()
        .filter(item -> item.getFinalGrade() == null)
        .map(item -> item.getStudentName())
        .collect(Collectors.toList());
    
    if (!alumnosSinNota.isEmpty()) {
        throw new PortalDocenteException(
            ErrorCode.INVALID_REQUEST,
            "No se puede cerrar acta. Alumnos sin nota: " + 
            String.join(", ", alumnosSinNota)
        );
    }
    
    // ... persistir acta ...
}
```

---

### HC-11: CorrelationId no Propagado
**Ubicación**: Todo el sistema

**Problema**: 
- `CorrelationIdFilter` genera ID pero no se usa en logs/eventos
- Eventos se publican con `correlationId = null`

**Impacto**: Imposible trazar request end-to-end

**Solución**:
```java
// En servicios
import org.slf4j.MDC;

@Transactional
public AttendanceRecordDto upsertAttendance(...) {
    String correlationId = MDC.get("X-Correlation-Id");
    log.info("Upsert attendance - courseId={}, date={}, correlationId={}", 
        courseId, date, correlationId);
    
    // En evento
    EventEnvelope<T> envelope = EventEnvelope.of(
        "course.attendance.published",
        "teachers-portal",
        "1.0",
        payload,
        correlationId, // ← Usar MDC
        attributes
    );
}
```

---

## 🟡 Hallazgos Importantes (Prioridad MEDIA)

### HI-01: Falta Logging Estructurado
**Ubicación**: Todos los servicios

**Problema**: Logs inconsistentes o ausentes

**Solución**:
```java
@Transactional
public AttendanceRecordDto upsertAttendance(...) {
    String correlationId = MDC.get("X-Correlation-Id");
    log.info("[START] upsertAttendance - courseId={}, date={}, itemCount={}, correlationId={}", 
        courseId, date, request.items().size(), correlationId);
    
    try {
        // ... lógica ...
        log.info("[END] upsertAttendance - courseId={}, updated={}, correlationId={}", 
            courseId, updatedCount, correlationId);
        return result;
    } catch (Exception e) {
        log.error("[ERROR] upsertAttendance - courseId={}, correlationId={}", 
            courseId, correlationId, e);
        throw e;
    }
}
```

---

### HI-02: Query N+1 en Actas
**Ubicación**: `ActaService.getActs()`, `ActaService.buildItems()`

**Problema**: 
```java
// 1 query para registros
List<RegistroAsistencia> registros = registroRepository.findByCursoId(courseId);

// N queries (uno por registro)
for (RegistroAsistencia reg : registros) {
    itemAsistenciaRepository.findByRegistroAsistenciaId(reg.getId());
}
```

**Solución**: Usar JOIN FETCH o batch fetch
```java
// Opción A: Custom query
@Query("SELECT r FROM RegistroAsistencia r " +
       "LEFT JOIN FETCH r.items " +
       "WHERE r.cursoId = :cursoId")
List<RegistroAsistencia> findByCursoIdWithItems(@Param("cursoId") Long cursoId);

// Opción B: Batch fetch
@BatchSize(size = 10)
@OneToMany(mappedBy = "registro")
private List<ItemAsistencia> items;
```

---

### HI-03: Sin Tests de Integración
**Ubicación**: `src/test/`

**Problema**: Solo 3 tests unitarios, 0 tests de integración

**Solución**: Crear smoke tests mínimos
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SmokeTests {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void healthEndpointWorks() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }
    
    @Test
    void swaggerUiAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
            .andExpect(status().is3xxRedirection());
    }
    
    @Test
    void getMeRequiresAuth() throws Exception {
        mockMvc.perform(get("/teachers/me"))
            .andExpect(status().isUnauthorized());
    }
}
```

---

### HI-04: Validaciones Jakarta Incompletas
**Ubicación**: DTOs de request

**Problema**: Algunos DTOs no tienen validaciones `@NotNull`, `@Size`, etc.

**Solución**:
```java
public record AttendanceUpsertRequest(
    @NotNull(message = "La lista de items es obligatoria")
    @Size(min = 1, message = "Debe incluir al menos un alumno")
    List<AttendanceItemRequest> items
) {}

public record AttendanceItemRequest(
    @NotNull(message = "El ID del alumno es obligatorio")
    Long studentId,
    
    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "PRESENTE|AUSENTE|TARDANZA|JUSTIFICADO", 
             message = "Estado inválido")
    String status
) {}
```

---

### HI-05: UsuarioCreateDTO No Usado
**Ubicación**: `application/dto/UsuarioCreateDTO.java`

**Problema**: DTO declarado pero sin endpoint que lo use

**Solución**: Eliminar (YAGNI principle)

---

### HI-06: MockTeacherFilter Aún Activo
**Ubicación**: `infrastructure/security/MockTeacherFilter.java`

**Problema**: Filtro mock podría estar activo en producción

**Solución**:
```java
@Component
@ConditionalOnProperty(
    prefix = "portal.docente.security",
    name = "mock-teacher",
    havingValue = "true",
    matchIfMissing = false // ← Desactivado por defecto
)
public class MockTeacherFilter extends OncePerRequestFilter {
    // ...
}
```

---

### HI-07: Jackson Config No Documentado
**Ubicación**: `infrastructure/config/JacksonConfig.java`

**Verificar**:
- ¿Zona horaria configurada? (OffsetDateTime serialization)
- ¿Formato ISO 8601?
- ¿BigDecimal sin notación científica?

**Solución**: Crear test que verifique serialización
```java
@SpringBootTest
class JacksonConfigTest {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void offsetDateTimeSerializesToISO() throws Exception {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        String json = objectMapper.writeValueAsString(Map.of("timestamp", now));
        assertThat(json).contains("T");
        assertThat(json).contains("-03:00");
    }
    
    @Test
    void bigDecimalSerializesWithoutScientificNotation() throws Exception {
        BigDecimal balance = new BigDecimal("1234567890.12");
        String json = objectMapper.writeValueAsString(Map.of("amount", balance));
        assertThat(json).doesNotContain("E");
        assertThat(json).contains("1234567890.12");
    }
}
```

---

### HI-08: Puertos Sin Implementación
**Ubicación**: `domain/ports/`

**Problema**: 6 puertos declarados sin adapters (solo interfaces vacías)

**Estado actual**:
- NotificacionPort ✗
- CuentaPort ✗
- CursosPort ✗
- EventosAcademicosPort ✗
- ComedorPort ✗
- TiendaPort ✗

**Solución**: 
1. Por ahora: Documentar en Javadoc que son "contratos futuros"
2. Crear mocks básicos solo si se necesitan
3. No forzar implementación prematura (YAGNI)

---

## 🟢 Hallazgos Deseables (Prioridad BAJA)

### HD-01 a HD-15: Mejoras Incrementales
- Renombrar DTOs a español con @JsonProperty
- Extraer constantes mágicas (75%, 7.0, etc.)
- Agregar Javadoc a métodos públicos
- Consolidar TeacherCourseDto + MyCoursesDto
- Agregar índices DB para queries frecuentes
- Parametrizar zona horaria en tests
- Crear utilidad compartida para normalización
- Agregar cache en queries de solo lectura
- Implementar soft delete con auditoría
- Agregar health checks custom (DB, RabbitMQ)
- Documentar decisiones arquitectónicas (ADRs)
- Crear script de smoke test manual
- Agregar métricas con Micrometer
- Configurar retry policy para eventos
- Implementar Dead Letter Queue

---

## 📊 Métricas del Sistema

### Cobertura de Tests
- **Unitarios**: 3 tests (AttendanceServiceTest, GradeServiceTest, AccountServiceTest)
- **Integración**: 0 tests
- **Smoke**: 0 tests
- **Cobertura estimada**: <5%

### Transaccionalidad
- **Con @Transactional**: 15+ métodos ✓
- **Sin @Transactional** (escritura): 0 ✓
- **readOnly correctamente marcado**: Mayoría ✓

### Eventos
- **Total routing keys**: 4
- **Eventos batch**: 0 (todos individuales)
- **Con idempotencia**: 1 (publishGrades)
- **Sin idempotencia**: 3

---

## 🎯 Plan de Acción Recomendado

### Sprint 1: Estabilización (1-2 días)
1. ✅ HC-01: Unificar outbox (eliminar EventoOutbox)
2. ✅ HC-07: Estandarizar nomenclatura DTOs
3. ✅ HI-05: Eliminar UsuarioCreateDTO
4. ✅ HI-03: Crear smoke tests básicos
5. ✅ HI-06: Configurar MockTeacherFilter con property

### Sprint 2: Consistencia (2-3 días)
6. ✅ HC-04: Extraer método común en ActaService
7. ✅ HC-03: Implementar Outbox Pattern completo
8. ✅ HC-02: Cambiar eventos a batch
9. ✅ HI-01: Agregar logging estructurado
10. ✅ HC-11: Propagar correlationId

### Sprint 3: Robustez (2-3 días)
11. ✅ HC-09: Idempotencia en asistencia
12. ✅ HC-10: Validación completitud actas
13. ✅ HC-06: Validar solapamientos disponibilidad
14. ✅ HC-05: Mejorar operación replace availability
15. ✅ HI-04: Completar validaciones Jakarta

### Sprint 4: Configurabilidad (1-2 días)
16. ✅ HC-08: Externalizar reglas de negocio
17. ✅ HI-07: Verificar/documentar Jackson config
18. ✅ HI-02: Optimizar queries N+1

---

## 📝 Contratos Congelados

**Documentos baseline**:
- `/docs/contracts/openapi-baseline.json` (pendiente exportar con app arriba)
- `/docs/contracts/events-baseline.md` ✅
- `/docs/contracts/dtos-baseline.md` ✅

**Flujos documentados**:
- `/docs/flows/asistencia-flow.md` ✅
- `/docs/flows/notas-flow.md` ✅
- `/docs/flows/disponibilidad-flow.md` ✅
- `/docs/flows/actas-flow.md` ✅

---

## ✅ Criterios de Éxito

Antes de dar por completada cualquier mejora:

1. ✅ OpenAPI nuevo = OpenAPI baseline (rutas y campos idénticos)
2. ✅ Eventos: mismas routing keys, payloads compatibles
3. ✅ Smoke tests pasan
4. ✅ App levanta sin errores
5. ✅ Logs muestran correlationIds
6. ✅ Tests de regresión pasan

---

**Próximo paso**: Implementar Sprint 1 (Estabilización) siguiendo orden propuesto.
