# Flujo: Asistencia (Attendance)

## Arquitectura del Flujo

```
AttendanceController → AttendanceService → Repositories → Eventos
                          ↓
                    CourseAccessService (validación acceso)
```

## Endpoints

### 1. GET /courses/{courseId}/attendance/{date}
**Propósito**: Obtener registro de asistencia de un curso en una fecha

**Flujo**:
1. `AttendanceController.get(courseId, date)`
2. `AttendanceService.getAttendance(courseId, date)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(courseId, ATTENDANCE_ROLES)`
   - ATTENDANCE_ROLES = {TITULAR, AYUDANTE}
4. Queries:
   - `registroAsistenciaRepository.findByCursoIdAndFecha(courseId, date)`
   - `itemAsistenciaRepository.findByRegistroAsistenciaId(registroId)`
   - `inscripcionRepository.findByCursoId(courseId)`
5. Response: `AttendanceRecordDto`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 2. PUT /courses/{courseId}/attendance/{date}
**Propósito**: Crear/actualizar asistencia de alumnos en una fecha

**Flujo**:
1. `AttendanceController.upsert(courseId, date, request)`
2. `AttendanceService.upsertAttendance(courseId, date, request)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(courseId, ATTENDANCE_ROLES)`
   - Fecha debe estar en calendario del curso (`fechaCalendarioRepository`)
   - Estados válidos: {PRESENTE, AUSENTE, TARDANZA, JUSTIFICADO}
   - Alumnos deben estar inscritos en el curso
4. Lógica:
   - Buscar o crear `RegistroAsistencia` para (curso, fecha)
   - Por cada item en request:
     - Buscar o crear `ItemAsistencia` para (registro, alumnoId)
     - Actualizar estado
     - **Publicar evento** `course.attendance.published` por cada alumno
5. Queries:
   - `registroAsistenciaRepository.findByCursoIdAndFecha()` o `.save()`
   - `itemAsistenciaRepository.findByRegistroAsistenciaIdAndAlumnoId()` o `.save()`
   - `inscripcionRepository.findByCursoId()`
   - `fechaCalendarioRepository.existsByCursoIdAndFecha()`
6. Response: `AttendanceRecordDto` actualizado

**Transaccionalidad**: @Transactional  
**Eventos**: 
- `course.attendance.published` (uno por cada alumno con asistencia modificada)
  - Routing key: `course.attendance.published`
  - Payload: `AttendanceEventPayload`

---

### 3. GET /courses/{courseId}/attendance:summary
**Propósito**: Obtener resumen de asistencia del curso

**Flujo**:
1. `AttendanceController.summary(courseId)`
2. `AttendanceService.getAttendanceSummary(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(courseId, ATTENDANCE_ROLES)`
4. Queries:
   - `registroAsistenciaRepository.findByCursoId(courseId)`
   - `itemAsistenciaRepository.findByRegistroAsistenciaId()` (múltiples)
   - `inscripcionRepository.findByCursoId(courseId)`
5. Lógica:
   - Agregar por alumno: contar PRESENTE, AUSENTE, TARDANZA, JUSTIFICADO
   - Calcular % de asistencia
6. Response: `AttendanceSummaryDto`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

## Entidades Tocadas

1. **RegistroAsistencia** (tabla: `registro_asistencia`)
   - Campos: id, cursoId, fecha, creadoEn, actualizadoEn
   - Relación: 1:N con ItemAsistencia

2. **ItemAsistencia** (tabla: `item_asistencia`)
   - Campos: id, registroAsistenciaId, alumnoId, estado (enum), creadoEn, actualizadoEn
   - Enum: EstadoAsistencia {PRESENTE, AUSENTE, TARDANZA, JUSTIFICADO}

3. **Inscripcion** (tabla: `inscripcion`, read-only)
   - Para obtener lista de alumnos del curso

4. **FechaClaseCalendario** (tabla: `fecha_clase_calendario`, read-only)
   - Para validar que la fecha es válida para el curso

5. **Curso** (tabla: `curso`, read-only via CourseAccessService)
   - Para validar acceso y permisos

---

## Excepciones de Negocio

| Código | Condición | HTTP Status |
|--------|-----------|-------------|
| COURSE_NOT_FOUND | Curso no existe | 404 |
| FORBIDDEN | Docente sin rol TITULAR/AYUDANTE | 403 |
| INVALID_STATE | Estado de asistencia inválido | 400 |
| CLASS_DATE_NOT_FOUND | Fecha no está en calendario del curso | 404 |

---

## Dependencias de Servicios

- **CourseAccessService**: Validación de acceso y roles
  - `requireAccessWithRoles(courseId, roles)`
  - Lanza `PortalDocenteException` si no tiene acceso

---

## Mejoras Identificadas

### Críticas
1. ⚠️ **Falta @Transactional** en `upsertAttendance()`: Escrituras múltiples sin transacción
2. ⚠️ **Evento por alumno**: Si son 50 alumnos, publica 50 eventos (considerar batch)
3. ⚠️ **Sin idempotencia**: Múltiples PUT con mismo payload pueden duplicar eventos

### Deseables
1. ℹ️ **Logging estructurado**: Agregar logs de entrada/salida con correlationId
2. ℹ️ **Validación de negocio**: ¿Se puede tomar asistencia de fechas futuras?
3. ℹ️ **Performance**: Query N+1 al obtener items por cada registro

---

## Tests Actuales
- `AttendanceServiceTest.upsertAttendanceInvalidState()`: Valida rechazo de estados inválidos
- **Faltantes**: 
  - Test de happy path (crear asistencia)
  - Test de actualización (modificar asistencia existente)
  - Test de publicación de eventos
  - Test de validación de calendario
