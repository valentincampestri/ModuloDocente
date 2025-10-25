# Flujo: Notas/Evaluaciones (Grades)

## Arquitectura del Flujo

```
AssessmentController → GradeService → Repositories → Eventos
                          ↓
                    CourseAccessService (validación acceso)
```

## Endpoints

### 1. GET /courses/{courseId}/assessments
**Propósito**: Listar evaluaciones de un curso

**Flujo**:
1. `AssessmentController.listAssessments(courseId)`
2. `GradeService.getAssessments(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccess(courseId)`
4. Queries:
   - `evaluacionRepository.findByCursoId(courseId)`
5. Response: `List<AssessmentDto>`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 2. POST /courses/{courseId}/assessments
**Propósito**: Crear nueva evaluación para un curso

**Flujo**:
1. `AssessmentController.createAssessment(courseId, request)`
2. `GradeService.createAssessment(courseId, request)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(courseId, WRITE_ROLES)`
   - WRITE_ROLES = {TITULAR}
   - Tipo de evaluación válido (enum)
4. Lógica:
   - Crear `Evaluacion` con estado DRAFT
   - Generar `assessmentId` único
5. Queries:
   - `evaluacionRepository.save(evaluacion)`
6. Response: `AssessmentDto`

**Transaccionalidad**: @Transactional  
**Eventos**: Ninguno

---

### 3. GET /assessments/{assessmentId}/grades
**Propósito**: Obtener notas de una evaluación

**Flujo**:
1. `AssessmentController.listGrades(assessmentId)`
2. `GradeService.getGrades(assessmentId)`
3. Validaciones:
   - Evaluación existe
   - `courseAccessService.requireAccess(evaluacion.cursoId)`
4. Queries:
   - `evaluacionRepository.findByAssessmentId(assessmentId)`
   - `calificacionRepository.findByAssessmentId(assessmentId)`
   - `inscripcionRepository.findByCursoId(cursoId)`
5. Lógica:
   - Combinar inscripciones con calificaciones
   - Si alumno no tiene nota, devolver null
6. Response: `List<GradeDto>`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 4. PUT /assessments/{assessmentId}/grades
**Propósito**: Crear/actualizar notas de alumnos (DRAFT)

**Flujo**:
1. `AssessmentController.upsertGrades(assessmentId, request)`
2. `GradeService.upsertGrades(assessmentId, request)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(curso.id, WRITE_ROLES)`
   - Notas válidas: números 1-10, "AUSENTE", o null
   - Alumnos inscritos en el curso
4. Lógica:
   - Por cada nota en request:
     - Normalizar valor (trim, uppercase)
     - Buscar o crear `Calificacion`
     - Actualizar valor
   - **NO publica eventos** (solo en publish)
5. Queries:
   - `evaluacionRepository.findByAssessmentId()`
   - `calificacionRepository.findByAssessmentIdAndAlumnoId()` o `.save()`
   - `inscripcionRepository.findByCursoId()`
6. Response: 204 No Content

**Transaccionalidad**: @Transactional  
**Eventos**: Ninguno (solo draft, eventos en publish)

---

### 5. POST /assessments/{assessmentId}:publish
**Propósito**: Publicar notas (cambiar a PUBLISHED y emitir eventos)

**Flujo**:
1. `AssessmentController.publish(assessmentId, idempotencyKey)`
2. `GradeService.publishGrades(assessmentId, idempotencyKey)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(curso.id, WRITE_ROLES)`
   - Evaluación en estado DRAFT
   - Idempotencia: verificar si ya se publicó con este idempotencyKey
4. Lógica:
   - Cambiar evaluacion.estado = PUBLISHED
   - Por cada calificación:
     - **Publicar evento** `exam.grade.published`
   - Guardar registro de idempotencia
5. Queries:
   - `evaluacionRepository.findByAssessmentId()` y `.save()`
   - `calificacionRepository.findByAssessmentId()`
   - `registroIdempotenciaRepository.existsByContextoAndClave()`
   - `registroIdempotenciaRepository.save()`
6. Response: `GradesPublishResponse`
   - assessmentId, publishedCount, publishedAt

**Transaccionalidad**: @Transactional  
**Eventos**: 
- `exam.grade.published` (uno por cada calificación)
  - Routing key: `exam.grade.published`
  - Payload: `GradePublishedEvent`

---

### 6. GET /courses/{courseId}/grades
**Propósito**: Obtener todas las notas del curso (consolidado)

**Flujo**:
1. `AssessmentController.courseGrades(courseId)`
2. `GradeService.getCourseGrades(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccess(courseId)`
4. Queries:
   - `evaluacionRepository.findByCursoId(courseId)`
   - `calificacionRepository.findByAssessmentIdIn(assessmentIds)`
   - `inscripcionRepository.findByCursoId(courseId)`
5. Lógica:
   - Agrupar calificaciones por alumno
   - Devolver matriz: alumno x evaluaciones
6. Response: `List<CalificacionCursoDTO>`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

## Entidades Tocadas

1. **Evaluacion** (tabla: `evaluacion`)
   - Campos: assessmentId, cursoId, tipo (enum), titulo, fecha, peso, estado (DRAFT/PUBLISHED)
   - Enum: TipoEvaluacion {PARCIAL, FINAL, TP, QUIZ, etc.}

2. **Calificacion** (tabla: `calificacion`)
   - Campos: id, assessmentId, alumnoId, valor (String), creadoEn, actualizadoEn
   - Valor: "1"-"10", "AUSENTE", o null

3. **RegistroIdempotencia** (tabla: `registro_idempotencia`)
   - Campos: id, contexto, clave, creadoEn
   - Para evitar doble publicación

4. **Inscripcion** (tabla: `inscripcion`, read-only)
   - Para listar alumnos del curso

5. **Curso** (tabla: `curso`, read-only via CourseAccessService)
   - Para validar acceso y permisos

---

## Excepciones de Negocio

| Código | Condición | HTTP Status |
|--------|-----------|-------------|
| COURSE_NOT_FOUND | Curso no existe | 404 |
| ASSESSMENT_NOT_FOUND | Evaluación no existe | 404 |
| FORBIDDEN | Docente sin rol TITULAR | 403 |
| INVALID_REQUEST | Nota inválida (no es 1-10 ni AUSENTE) | 400 |
| CONFLICT | Evaluación ya publicada | 409 |

---

## Idempotencia

**Implementada en**: `publishGrades()`
- Header: `Idempotency-Key` (opcional)
- Si se provee: genera hash SHA-256 de (assessmentId + key)
- Verifica en `RegistroIdempotencia` si ya existe
- Si existe: retorna 409 Conflict o success (dependiendo de implementación)

---

## Mejoras Identificadas

### Críticas
1. ⚠️ **Evento por calificación**: Si son 50 alumnos, publica 50 eventos (considerar batch)
2. ⚠️ **Estado inconsistente**: Si falla evento después de cambiar estado a PUBLISHED, queda inconsistente
3. ⚠️ **Sin rollback de eventos**: No hay compensación si falla publicación parcial

### Deseables
1. ℹ️ **Logging estructurado**: Agregar logs de entrada/salida con correlationId
2. ℹ️ **Validación de negocio**: ¿Se puede publicar si hay alumnos sin nota?
3. ℹ️ **Performance**: Query N+1 posible en getCourseGrades
4. ℹ️ **Normalización**: Método `normalizeGrade()` podría ser utilidad compartida

---

## Tests Actuales
- `GradeServiceTest.upsertGradesInvalidValue()`: Valida rechazo de valores inválidos
- **Faltantes**: 
  - Test de happy path (crear evaluación, upsert notas, publicar)
  - Test de idempotencia
  - Test de publicación de eventos
  - Test de validación de permisos
