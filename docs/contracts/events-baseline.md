# Eventos RabbitMQ - Baseline

## Eventos Publicados (Routing Keys)

### 1. `course.attendance.published`
**Publisher**: AttendanceService  
**Clase Payload**: `AttendanceEventPayload`  
**Campos**:
- `eventId`: String (UUID)
- `occurredAt`: OffsetDateTime
- `courseId`: Long
- `term`: String (periodo)
- `studentId`: Long
- `attendanceStatus`: String (código de estado)
- `publishedBy`: Long (docente que publicó)

**Trigger**: Cuando se publica asistencia de un alumno  
**Ubicación**: `AttendanceService.publishAttendanceEvent()`

---

### 2. `exam.grade.published`
**Publisher**: GradeService  
**Clase Payload**: `GradePublishedEvent`  
**Campos**:
- `eventId`: String (UUID)
- `occurredAt`: OffsetDateTime
- `courseId`: Long
- `term`: String (periodo)
- `assessmentId`: Long
- `type`: TipoEvaluacion (enum)
- `studentId`: Long
- `grade`: String (valor de la nota)
- `publishedBy`: Long

**Trigger**: Cuando se publican notas de una evaluación  
**Ubicación**: `GradeService.publishGradeEvent()`

---

### 3. `act.closed`
**Publisher**: ActaService  
**Clase Payload**: `ActaClosedEvent`  
**Campos**:
- `eventId`: String (UUID)
- `occurredAt`: OffsetDateTime
- `actId`: Long
- `courseId`: Long
- `term`: String (periodo)
- `closedBy`: Long
- `students`: List<ActaClosedEvent.StudentSummary>
  - `studentId`: Long
  - `finalGrade`: String
  - `status`: EstadoInscripcion

**Trigger**: Cuando se cierra un acta de curso  
**Ubicación**: `ActaService.closeActa()`

---

### 4. `teacher.proposal.created`
**Publisher**: ProposalService  
**Clase Payload**: `ProposalCreatedEvent`  
**Campos**:
- `eventId`: String (UUID)
- `occurredAt`: OffsetDateTime
- `proposalId`: Long
- `teacherId`: Long
- `subjectId`: Long

**Trigger**: Cuando un docente crea una propuesta de dictado  
**Ubicación**: `ProposalService.publishProposalCreated()`

---

## Metadata Común (EventEnvelope)

Todos los eventos se envuelven en `EventEnvelope<T>` con:
- `eventId`: String (UUID único)
- `type`: String (routing key)
- `producer`: String = "teachers-portal"
- `schemaVersion`: String = "1.0"
- `occurredAt`: OffsetDateTime
- `correlationId`: String (opcional)
- `attributes`: Map<String, Object> (headers adicionales)
- `payload`: T (payload específico del evento)

## Exchange
- **Nombre**: Configurado en `RabbitConfig.EXCHANGE`
- **Tipo**: Topic (presumido, verificar en RabbitConfig)

## Implementaciones
1. **RabbitDomainEventPublisher**: Publica a RabbitMQ real (property: `portal.docente.events.enabled=true`)
2. **MockDomainEventPublisher**: Guarda en tabla `domain_event_log` (property: `portal.docente.events.enabled=false`)

## Notas
- Todos los eventos usan zona horaria configurada en `PortalDocenteProperties.timeZone`
- Los eventos incluyen `correlationId` para trazabilidad (pendiente implementar lectura de MDC)
- No hay retry ni Dead Letter Queue configurado (considerar para producción)
