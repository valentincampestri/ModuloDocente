# DTOs Públicos - Baseline

## Endpoints y DTOs Mapeados

### Módulo: Autenticación
- **POST /auth/login** → Request: (credentials) → Response: JwtResponse (custom)
- **POST /auth/refresh** → Request: RefreshRequest → Response: JwtResponse

### Módulo: Perfil Docente
- **GET /teachers/me** → TeacherProfileDto
- **GET /teachers/me/courses** → List<TeacherCourseDto>

### Módulo: Cursos (Teaching)
- **GET /courses/mine** → List<MyCoursesDto>
- **GET /courses/{courseId}** → CourseDetailDto
- **GET /courses/{courseId}/roster** → List<RosterItemDto>

### Módulo: Asistencia
- **GET /courses/{courseId}/attendance/{date}** → AttendanceRecordDto
- **PUT /courses/{courseId}/attendance/{date}** → Request: AttendanceUpsertRequest → AttendanceRecordDto
- **GET /courses/{courseId}/attendance:summary** → AttendanceSummaryDto

DTOs relacionados:
- AttendanceRecordDto
- AttendanceUpsertRequest
- AttendanceItemDto
- AttendanceItemRequest
- AttendanceSummaryDto

### Módulo: Evaluaciones y Notas
- **GET /courses/{courseId}/assessments** → List<AssessmentDto>
- **POST /courses/{courseId}/assessments** → Request: CreateAssessmentRequest → AssessmentDto
- **GET /assessments/{assessmentId}/grades** → List<GradeDto>
- **PUT /assessments/{assessmentId}/grades** → Request: GradesUpsertRequest → 204 No Content
- **POST /assessments/{assessmentId}:publish** → GradesPublishResponse
- **GET /courses/{courseId}/grades** → List<CalificacionCursoDTO>

DTOs relacionados:
- AssessmentDto
- CreateAssessmentRequest
- GradeDto
- GradesUpsertRequest
- GradesPublishResponse
- CalificacionCursoDTO

### Módulo: Actas
- **GET /courses/{courseId}/acts** → List<ActaDto>
- **GET /courses/{courseId}/acts:preview** → ActaPreviewDto
- **POST /courses/{courseId}/acts:confirm** → ActaDto

DTOs relacionados:
- ActaDto
- ActaPreviewDto
- ActaItemDto
- ItemAsistenciaDto

### Módulo: Propuestas de Dictado
- **GET /teachers/me/proposals** → List<ProposalDto>
- **POST /teachers/me/proposals** → Request: ProposalCreateRequest → ProposalDto
- **DELETE /teachers/me/proposals?subjectId={id}** → 204 No Content
- **POST /admin/proposals/decision** → Request: AdminDecisionRequest → ProposalDto

DTOs relacionados:
- ProposalDto
- ProposalCreateRequest
- AdminDecisionRequest

### Módulo: Disponibilidad
- **GET /teachers/me/availability** → List<AvailabilityBlockDto>
- **PUT /teachers/me/availability** → Request: AvailabilityUpsertRequest → 204 No Content

DTOs relacionados:
- AvailabilityBlockDto
- AvailabilityUpsertRequest

### Módulo: Notificaciones
- **GET /teachers/me/notifications** → List<NotificationDto>
- **POST /teachers/me/notifications/{id}:read** → 204 No Content

DTOs relacionados:
- NotificationDto

### Módulo: Calendario
- **GET /teachers/me/calendar** → List<CalendarEventDto>

DTOs relacionados:
- CalendarEventDto

### Módulo: Cuenta/Billetera
- **GET /teachers/me/account/balance** → AccountBalanceDto
- **PUT /teachers/me/account/balance** → Request: BalanceTopUpRequest → BalanceTopUpResponse
- **GET /teachers/me/canteen/reservations** → List<CanteenReservationDto>
- **GET /teachers/me/canteen/reservations:export** → CSV file
- **GET /teachers/me/store/orders** → List<StoreOrderDto>
- **GET /teachers/me/store/orders:export** → CSV file

DTOs relacionados:
- AccountBalanceDto
- BalanceTopUpRequest
- BalanceTopUpResponse
- CanteenReservationDto
- StoreOrderDto

---

## DTOs Obsoletos o No Usados en Endpoints REST
- **UsuarioCreateDTO**: No se usa en ningún controlador actual

---

## Observaciones

### Inconsistencias de Nomenclatura
1. **CalificacionCursoDTO** vs **GradeDto**: 
   - CalificacionCursoDTO usa sufijo "DTO" en mayúsculas
   - Resto de DTOs usa sufijo "Dto" con solo D mayúscula
   
2. **ItemAsistenciaDto** vs **AttendanceItemDto**:
   - Uno en español, otro en inglés
   - Representan conceptos similares
   
3. **UsuarioCreateDTO**:
   - Usa sufijo "DTO" mayúsculas
   - No se usa en ningún endpoint

### DTOs sin Documentación de Campos
Todos los DTOs necesitan documentación Javadoc de sus campos para generar OpenAPI completo.

### Posibles Consolidaciones
1. **AttendanceItemDto** + **ItemAsistenciaDto**: Parecen duplicados conceptuales
2. **TeacherCourseDto** + **MyCoursesDto**: Solapamiento de información de cursos

---

## Campos JSON Críticos a Preservar

Al renombrar DTOs internamente, estos nombres JSON **NO DEBEN CAMBIAR** (usar @JsonProperty si se refactoriza):

### AttendanceRecordDto
- `date`, `courseId`, `items[]`

### GradeDto
- `studentId`, `grade`, `studentName`

### ActaDto
- `id`, `courseId`, `term`, `closedAt`, `closedBy`, `items[]`

### ProposalDto
- `id`, `teacherId`, `subjectId`, `status`, `createdAt`

### NotificationDto
- `id`, `title`, `message`, `timestamp`, `read`

### AccountBalanceDto
- `balance` (BigDecimal, 2 decimales)

(Lista completa requiere inspección de cada DTO)
