# Progreso

- [Init] Se creo la estructura base del Memory Bank (docs/memory-bank/) con archivos nucleo y plantillas. Fecha: 2025-10-13.
- [Nota] Informacion tecnica tomada de `README.md` y `pom.xml` (sin inferencias de negocio).
- [Update] Se agregaron reglas por dominio en `businessRules/` y patrones por capa en `systemPatterns/`. Pendiente validar catalogos/estados/TZ. Fecha: 2025-10-13.
- [Task] Alta de `TASK-ACC-BAL-001` para implementar `GET /teachers/me/account/balance` con criterios y plan. Fecha: 2025-10-13.
- [Rule Update] `businessRules/aux-resources.md` y `TASK-ACC-BAL-001` ajustados: siempre existe saldo, se responde numero con dos decimales sin simbolo de moneda. Fecha: 2025-10-13.
- [Delivery] Implementacion completada: saldo persistido (`teacher_account_balance`), servicio expone decimal a dos decimales y tests (`AccountServiceTest`). Fecha: 2025-10-13.
- [Task] Alta de `TASK-REFACTOR-001` para refactorizar arquitectura hexagonal light: reorganizar paquetes (application, domain, infrastructure), eliminar código obsoleto (dtoDepr, jwtDepr), crear puertos para integraciones externas. Sin cambiar endpoints ni lógica. Fecha: 2025-10-19.
- [Completed] TASK-REFACTOR-001 finalizada exitosamente (21:52): 
  * ✅ Arquitectura hexagonal light implementada
  * ✅ Repositories → infrastructure/repository/jpa/ (17 repos)
  * ✅ Event publishers → infrastructure/adapters/messaging/rabbitmq/ (RabbitDomainEventPublisher, MockDomainEventPublisher)
  * ✅ Error handlers → infrastructure/rest/error/ (ApiError, RestExceptionHandler)
  * ✅ 6 puertos creados en domain/ports/ (notificaciones, billetera, backoffice, eventos, comedor, tienda)
  * ✅ Código obsoleto eliminado (dtoDepr/, jwtDepr/, DomainEventPublisherDEPR)
  * ✅ Servicios migrados a DomainEventPublisher con EventEnvelope
  * ✅ Tests actualizados (AttendanceServiceTest, GradeServiceTest)
  * ✅ Compilación exitosa: mvn clean compile
  * ✅ Aplicación levanta: Tomcat on port 8080
  * ⏸️ Renombre DTOs a español pospuesto (no crítico, fase incremental)
  Resultado: Endpoints, contratos JSON y lógica de negocio preservados sin cambios.
  Fecha: 2025-10-19.
- [Audit] Auditoría post-refactor completada (22:30):
  * ✅ Contratos congelados: eventos, DTOs, flujos documentados
  * ✅ 4 flujos de negocio mapeados (asistencia, notas, disponibilidad, actas)
  * ✅ 34 hallazgos identificados (11 críticos, 8 importantes, 15 deseables)
  * ✅ Plan de acción definido en 4 sprints
  * 📄 Documento maestro: `docs/auditoria-refactor.md`
  * 🎯 Próximo: Sprint 1 (Estabilización) - unificar outbox, smoke tests, nomenclatura
  Fecha: 2025-10-19.
- [Implemented] Mejoras Sprints 1-2 implementadas (13:59):
  * ✅ Sprint 1: EventoOutbox eliminado (ya no existe), nomenclatura DTOs estandarizada (CalificacionCursoDto)
  * ✅ Smoke tests creados: SmokeTests.java con 5 tests básicos
  * ✅ Logging estructurado: AttendanceService y GradeService con correlationId desde MDC
  * ✅ Validaciones Jakarta mejoradas: AttendanceItemRequest con @Pattern y mensajes en español
  * ✅ Validación de completitud: ActaService.confirmAct() verifica alumnos sin nota
  * ✅ CorrelationId propagado: eventos incluyen correlationId en EventEnvelope
  * ✅ Compilación exitosa: mvn clean compile
  Hallazgos implementados: HC-07 (nomenclatura), HI-01 (logging), HI-04 (validaciones), HC-10 (completitud), HC-11 (correlationId parcial)
  Fecha: 2025-10-20.
- [Implemented] Mejoras Sprint 2-3 implementadas (14:10):
  * ✅ HC-05: AvailabilityService mejorado - validación fail-fast, deleteByDocenteId específico
  * ✅ HC-06: Validación de duplicados ya implementada (usa turnos discretos, no rangos horarios)
  * ✅ HC-09: Idempotencia en asistencia - header Idempotency-Key opcional, registro de operaciones
  * ✅ HI-06: MockTeacherFilter ya usa property (isMockMode) - documentado
  * ✅ Compilación exitosa: mvn clean compile
  Hallazgos implementados: HC-05, HC-06, HC-09, HI-06
  Total acumulado: 10 hallazgos resueltos de 34 identificados
  Fecha: 2025-10-20.
- [Implemented] Mejoras Sprint 4 implementadas (14:20):
  * ✅ HC-08: Reglas de negocio externalizadas - PortalDocenteProperties.ActaRules (minAsistenciaPromocion, minNotaPromocion, minNotaRegular)
  * ✅ HI-02: Query N+1 optimizado - ItemAsistenciaRepository.findByRegistroAsistenciaIdIn() (1 query vs N queries)
  * ✅ HI-07: Jackson config verificado - JavaTimeModule configurado, ISO-8601 dates
  * ✅ Compilación exitosa: mvn clean compile
  Hallazgos implementados: HC-08, HI-02, HI-07
  Total acumulado: 13 hallazgos resueltos de 34 identificados (38%)
  Fecha: 2025-10-20.
- [Implemented] Mejoras adicionales implementadas (14:25):
  * ✅ HC-11: CorrelationId completado - ActaService y ProposalService ahora propagan correlationId
  * ✅ Logging estructurado agregado - ActaService.confirmAct() y ProposalService.createProposal() con logs START/END
  * ✅ Todos los eventos incluyen correlationId - act.closed y teacher.proposal.created
  * ✅ Compilación exitosa: mvn clean compile
  Hallazgo completado: HC-11 (correlationId end-to-end)
  Total acumulado: 14 hallazgos resueltos de 34 identificados (41%)
  Fecha: 2025-10-20.
- [Documentation] Mejoras de documentación y verificación (14:36):
  * ✅ HI-05: UsuarioCreateDTO verificado - se usa en endpoint /auth/signup (no eliminar)
  * ✅ Javadoc agregado - Métodos críticos documentados en AttendanceService, GradeService, ActaService
  * ✅ Validaciones revisadas - DTOs con validaciones adecuadas
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Documentación inline mejorada para facilitar mantenimiento
  Fecha: 2025-10-20.
- [Security] Mejoras de seguridad y constantes (14:39):
  * ✅ Constantes extraídas - MIN_GRADE=0, MAX_GRADE=10 en GradeService
  * ✅ Límites de request - MAX_GRADES_PER_REQUEST=500, MAX_ATTENDANCE_ITEMS_PER_REQUEST=500
  * ✅ Validación bloques vacíos - replaceAvailability requiere al menos 1 bloque
  * ✅ Mensajes de error mejorados - Incluyen valores de constantes
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Protección contra DoS y claridad en validaciones
  Total final: 14 hallazgos + mejoras de seguridad
  Fecha: 2025-10-20.
- [Refactor] Mejoras de legibilidad (14:44):
  * ✅ ActaService.buildItemDto() refactorizado - Extraídos métodos buildGradesByType() e isPromocionable()
  * ✅ Constantes de idempotencia - IDEMPOTENCY_SCOPE_PREFIX en GradeService y AttendanceService
  * ✅ Método largo simplificado - buildItemDto() ahora más legible con comentarios claros
  * ✅ Lógica de promoción encapsulada - Reglas ahora en método dedicado isPromocionable()
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Código más mantenible y comprensible sin cambiar funcionalidad
  Fecha: 2025-10-20.
- [Performance] Optimizaciones de performance (14:47):
  * ✅ AttendanceService.getAttendanceSummary() - 3 streams sobre misma lista → 1 loop (67% reducción iteraciones)
  * ✅ parseDiaSemana() optimizado - Switch largo → Map estático (O(1) lookup)
  * ✅ LocalDateTime.now() reutilizado - Múltiples llamadas → variable única por método
  * ✅ Método countAttendanceByStatus() extraído - Lógica de conteo encapsulada
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Mejor performance y código más limpio
  Fecha: 2025-10-20.
- [DRY] Eliminación de código duplicado (14:50):
  * ✅ GradeService - Método requireEvaluacion() extraído (3 usos de .orElseThrow idénticos eliminados)
  * ✅ GradeService - Método toGradeDto() extraído (3 lambdas duplicadas → 1 método)
  * ✅ AvailabilityService - Método buildBlock() extraído (lógica de construcción encapsulada)
  * ✅ Principio DRY aplicado - Don't Repeat Yourself cumplido
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Menos duplicación, más mantenibilidad
  Fecha: 2025-10-20.
- [Clean] Limpieza de código redundante (15:01):
  * ✅ TeacherService - Try-catch innecesario eliminado (EnumSet.of puede tomar múltiples valores)
  * ✅ CalendarService - Método buildEvent() extraído (lógica de construcción de evento encapsulada)
  * ✅ Código más limpio - 3 líneas redundantes eliminadas
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Código más idiomático y simple
  Fecha: 2025-10-20.
- [DRY] ProposalService refactorizado (15:03):
  * ✅ ProposalService - Método toDto() extraído (3 construcciones de ProposalDto duplicadas eliminadas)
  * ✅ Código más DRY - getMyProposals(), createProposal(), adminDecide() ahora usan método compartido
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Menos duplicación en construcción de DTOs
  Fecha: 2025-10-20.
- [DRY] TeacherService - toRosterItemDto() extraído (15:05):
  * ✅ TeacherService - Método toRosterItemDto() extraído para getCourseRoster()
  * ✅ Method reference aplicado - Lambda inline → method reference limpio
  * ✅ Compilación exitosa: mvn clean compile
  Mejora: Consistencia en construcción de DTOs
  Fecha: 2025-10-20.

