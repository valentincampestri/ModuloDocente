# Flujo: Actas de Curso (Acts)

## Arquitectura del Flujo

```
ActaController → ActaService → Repositories → Eventos
                    ↓
              CourseAccessService (validación acceso)
```

## Endpoints

### 1. GET /courses/{courseId}/acts
**Propósito**: Listar actas cerradas de un curso

**Flujo**:
1. `ActaController.list(courseId)`
2. `ActaService.getActs(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccess(courseId)`
4. Queries:
   - `actaRepository.findByCursoId(courseId)`
   - Por cada acta: `actaItemRepository.findByActaId(actaId)`
5. Response: `List<ActaDto>`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 2. GET /courses/{courseId}/acts:preview
**Propósito**: Previsualizar acta antes de cerrar

**Flujo**:
1. `ActaController.preview(courseId)`
2. `ActaService.previewAct(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccess(courseId)`
4. Queries:
   - `evaluacionRepository.findByCursoId(courseId)`
   - `calificacionRepository.findByAssessmentIdIn(assessmentIds)`
   - `registroAsistenciaRepository.findByCursoId(courseId)`
   - `itemAsistenciaRepository.findByRegistroAsistenciaId()` (múltiples)
   - `inscripcionRepository.findByCursoId(courseId)`
5. Lógica:
   - Calcular nota final por alumno (promedio ponderado de evaluaciones)
   - Calcular % de asistencia
   - Determinar estado final: REGULAR, LIBRE, PROMOCION
   - **NO persiste nada**, solo retorna preview
6. Response: `ActaPreviewDto`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 3. POST /courses/{courseId}/acts:confirm
**Propósito**: Cerrar acta definitivamente

**Flujo**:
1. `ActaController.confirm(courseId)`
2. `ActaService.confirmAct(courseId)`
3. Validaciones:
   - `courseAccessService.requireAccessWithRoles(courseId, {TITULAR})`
   - Curso aún no tiene acta cerrada
4. Lógica:
   - Ejecutar **misma lógica** que preview (calcular notas + asistencia)
   - Crear `Acta` con estado CERRADA
   - Por cada alumno: crear `ActaItem` con nota final y estado
   - **Publicar evento** `act.closed` con todos los items
5. Queries:
   - `actaRepository.existsByCursoId()` (validación)
   - `actaRepository.save(nuevaActa)`
   - `actaItemRepository.saveAll(items)`
   - Mismas queries que preview para calcular datos
6. Response: `ActaDto` (acta recién creada)

**Transaccionalidad**: @Transactional  
**Eventos**: 
- `act.closed` (uno solo con todos los alumnos)
  - Routing key: `act.closed`
  - Payload: `ActaClosedEvent`
  - Incluye array completo de `StudentSummary`

---

## Entidades Tocadas

1. **Acta** (tabla: `acta`)
   - Campos: id, cursoId, term (periodo), closedAt, closedBy, estado (CERRADA)
   - Una acta por curso

2. **ActaItem** (tabla: `acta_item`)
   - Campos: id, actaId, studentId, finalGrade, attendancePercentage, status (EstadoInscripcion)
   - Múltiples items por acta (uno por alumno)

3. **Evaluacion** (read-only)
   - Para obtener evaluaciones PUBLISHED del curso

4. **Calificacion** (read-only)
   - Para calcular nota final

5. **RegistroAsistencia** + **ItemAsistencia** (read-only)
   - Para calcular % de asistencia

6. **Inscripcion** (read-only)
   - Para listar alumnos

7. **Curso** (read-only via CourseAccessService)
   - Para validar acceso

---

## Lógica de Negocio Crítica

### Cálculo de Nota Final
- **Fórmula**: Promedio ponderado por peso de evaluación
- **Condición**: Solo evalua evaluaciones PUBLISHED
- **Redondeo**: A dos decimales

### Cálculo de Asistencia
- **Fórmula**: (PRESENTE + JUSTIFICADO + TARDANZA) / Total de clases * 100
- **Estados considerados**: PRESENTE, JUSTIFICADO, TARDANZA
- **Redondeo**: A dos decimales

### Determinación de Estado Final
**Reglas**:
1. Si asistencia < umbral mínimo (p.ej. 75%) → **LIBRE**
2. Si nota final >= 7 y asistencia >= 75% → **PROMOCION**
3. Si nota final >= 4 y asistencia >= 75% → **REGULAR**
4. Caso contrario → **LIBRE**

⚠️ **NOTA**: Las reglas exactas de promoción/regularidad **NO están explícitas** en el código. Requiere revisión de `ActaService.determinarEstado()` (si existe) o equivalente.

---

## Excepciones de Negocio

| Código | Condición | HTTP Status |
|--------|-----------|-------------|
| COURSE_NOT_FOUND | Curso no existe | 404 |
| FORBIDDEN | Docente sin rol TITULAR | 403 |
| CONFLICT | Acta ya cerrada para este curso | 409 |
| INVALID_REQUEST | No hay evaluaciones publicadas | 400 |

---

## Mejoras Identificadas

### Críticas
1. ⚠️ **Duplicación de lógica**: `preview()` y `confirm()` calculan lo mismo (DRY violation)
2. ⚠️ **Sin validación de completitud**: ¿Se puede cerrar acta con alumnos sin nota?
3. ⚠️ **Reglas de negocio hardcodeadas**: Umbrales de promoción/regularidad no configurables
4. ⚠️ **Sin auditoría**: No registra quién autorizó el cierre

### Deseables
1. ℹ️ **Refactor**: Extraer método `calcularDatosActa()` usado por preview y confirm
2. ℹ️ **Validación previa**: Verificar que todos los alumnos tienen al menos 1 nota
3. ℹ️ **Configuración**: Externalizar umbrales de asistencia/notas a properties
4. ℹ️ **Logging detallado**: Registrar decisiones de estado por alumno
5. ℹ️ **Evento enriquecido**: Incluir más metadata (curso nombre, docente nombre, etc.)

---

## Tests Actuales
- **Ninguno**
- **Faltantes**: 
  - Test de cálculo de nota final
  - Test de cálculo de asistencia
  - Test de determinación de estado
  - Test de preview vs confirm (mismos resultados)
  - Test de evento publicado
  - Test de validación de acta duplicada
