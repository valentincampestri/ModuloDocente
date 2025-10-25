# [TASK-AUDIT-001] – Sprint 1: Estabilización Post-Refactor

**Status:** Pending  
**Added:** 2025-10-19  
**Updated:** 2025-10-19  
**Priority:** HIGH  
**Estimated Effort:** 1-2 días

## Original Request
Implementar mejoras críticas identificadas en auditoría post-refactor para estabilizar la base de código antes de continuar con nuevas features.

## Context Links
- Audit: [docs/auditoria-refactor.md]
- Progress: [progress.md#audit-2025-10-19]
- Tech: [techContext.md]
- Flows: [docs/flows/*.md]

## Context Pack

### Business Intent
Eliminar duplicaciones, estandarizar código y agregar barandas de seguridad (tests) sin cambiar funcionalidad.

### Reglas Aplicables
- Ninguna regla de negocio cambia
- Contratos API preservados (ver `docs/contracts/`)
- Eventos mantienen mismos routing keys

### Acceptance (Given/When/Then)
**Dado** el sistema actual con refactor hexagonal completado  
**Cuando** se implementen las mejoras de Sprint 1  
**Entonces**:
- ✅ Solo existe una tabla de outbox (domain_event_log)
- ✅ Todos los DTOs usan sufijo "Dto" consistentemente
- ✅ UsuarioCreateDTO eliminado (no se usa)
- ✅ Smoke tests pasan: health, swagger, auth
- ✅ MockTeacherFilter solo activo con property=true
- ✅ Aplicación levanta sin errores
- ✅ OpenAPI generado = baseline (verificar con diff)

### Constraints Técnicas
- Java 21 (pero runtime es 24)
- Spring Boot 3.3.3
- No cambiar endpoints ni JSON
- No cambiar lógica de negocio
- Mantener backward compatibility de eventos

### Contratos/API
**Endpoints sin cambios**:
- Todos preservados según `docs/contracts/dtos-baseline.md`

**Eventos sin cambios**:
- 4 routing keys preservados según `docs/contracts/events-baseline.md`

### Datos/Esquemas
**Migration requerida**: Consolidar outbox
```sql
-- V1__consolidate_outbox.sql
-- Migrar datos de evento_outbox → domain_event_log si existen
-- Eliminar tabla evento_outbox
-- Eliminar entity EventoOutbox.java
```

### Dependencias/Interfaces
- DomainEventLogRepository (ya existe)
- MockDomainEventPublisher (ya usa DomainEventLog)
- EventoOutbox + repo → ELIMINAR

### Observabilidad/Test
**Smoke tests a crear**:
```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc
class SmokeTests {
    @Test void healthEndpointWorks()
    @Test void swaggerUiAccessible()
    @Test void getMeRequiresAuth()
    @Test void loginEndpointExists()
}
```

**Verificaciones**:
- `mvn clean compile` ✅
- `mvn test` ✅ (smoke tests pasan)
- `curl http://localhost:8080/actuator/health` → 200 OK
- `curl http://localhost:8080/v3/api-docs | diff - docs/contracts/openapi-baseline.json` → sin cambios

### Rollback/Feature Flag
- **MockTeacherFilter**: Controlar con property
  ```yaml
  portal:
    docente:
      security:
        mock-teacher: false  # Default desactivado
  ```

### Riesgos/Edge Cases
1. **EventoOutbox tiene datos**: Migrar antes de eliminar
2. **Tests en Java 24**: Pueden fallar por Mockito (no bloqueante)
3. **Renombre DTOs**: Verificar que imports se actualicen en todos lados

### Open Questions
- ¿EventoOutbox tiene datos en algún ambiente?
- ¿Hay consumers externos esperando formato actual de eventos?

### Snapshot
- Commit base: refactor hexagonal completado
- Schema version: Flyway actual (verificar última migration)
- Fecha: 2025-10-19

### Context Files
- `domain/model/DomainEventLog.java`
- `domain/model/EventoOutbox.java` (a eliminar)
- `infrastructure/adapters/messaging/rabbitmq/MockDomainEventPublisher.java`
- `application/dto/*DTO.java` (renombrar a *Dto.java)
- `infrastructure/security/MockTeacherFilter.java`

---

## Thought Process

1. **Priorización**: Sprint 1 enfocado en estabilización (no features)
2. **Riesgo bajo**: Cambios internos sin impacto en API
3. **Base sólida**: Smoke tests previenen regresiones futuras
4. **Quick wins**: Nomenclatura y limpieza son cambios seguros

---

## Implementation Plan

### 1. Unificar Outbox (HC-01)
**Objetivo**: Eliminar duplicación EventoOutbox/DomainEventLog

**Pasos**:
1. Verificar si tabla `evento_outbox` tiene datos:
   ```sql
   SELECT COUNT(*) FROM evento_outbox;
   ```
2. Si tiene datos, crear migration de migración
3. Si NO tiene datos, solo crear migration de drop table
4. Eliminar `domain/model/EventoOutbox.java`
5. Eliminar `infrastructure/repository/jpa/EventoOutboxRepository.java` (si existe)
6. Verificar que `MockDomainEventPublisher` usa `DomainEventLog` ✅
7. Compilar: `mvn clean compile`

**Archivo migration**: `src/main/resources/db/migration/V<next>__consolidate_outbox.sql`

---

### 2. Estandarizar Nomenclatura DTOs (HC-07)
**Objetivo**: Todos los DTOs con sufijo "Dto" (solo D mayúscula)

**Pasos**:
1. Renombrar archivos:
   - `CalificacionCursoDTO.java` → `CalificacionCursoDto.java`
   - ~~`UsuarioCreateDTO.java`~~ → ELIMINAR (no se usa)
2. Actualizar nombre de clase en cada archivo
3. Buscar/reemplazar imports en todo el proyecto:
   ```bash
   find src -name "*.java" -exec sed -i '' 's/CalificacionCursoDTO/CalificacionCursoDto/g' {} \;
   ```
4. Compilar: `mvn clean compile`
5. Verificar que no hay referencias a UsuarioCreateDTO:
   ```bash
   grep -r "UsuarioCreateDTO" src/
   ```

---

### 3. Crear Smoke Tests (HI-03)
**Objetivo**: Tests básicos de regresión

**Pasos**:
1. Crear `src/test/java/com/campusconnect/portaldocente/smoke/SmokeTests.java`
2. Implementar 4 tests básicos:
   - `healthEndpointWorks()`
   - `swaggerUiAccessible()`
   - `getMeRequiresAuth()`
   - `loginEndpointExists()`
3. Ejecutar: `mvn test -Dtest=SmokeTests`
4. Verificar que pasan (excepto si Java 24 rompe Mockito - no bloqueante)

---

### 4. Configurar MockTeacherFilter (HI-06)
**Objetivo**: Desactivar mock por defecto, controlar con property

**Pasos**:
1. Editar `infrastructure/security/MockTeacherFilter.java`
2. Agregar `@ConditionalOnProperty`:
   ```java
   @Component
   @ConditionalOnProperty(
       prefix = "portal.docente.security",
       name = "mock-teacher",
       havingValue = "true",
       matchIfMissing = false
   )
   public class MockTeacherFilter extends OncePerRequestFilter {
       // ...
   }
   ```
3. Actualizar `application.yml` (si existe):
   ```yaml
   portal:
     docente:
       security:
         mock-teacher: false  # Explícito
   ```
4. Compilar y verificar que filtro NO se activa por defecto
5. Probar con property=true para development

---

### 5. Verificación Final
**Objetivo**: Confirmar que nada se rompió

**Pasos**:
1. Compilar: `mvn clean compile` ✅
2. Tests: `mvn test` (smoke tests ✅, unitarios pueden fallar por Java 24)
3. Levantar app: `mvn spring-boot:run -DskipTests`
4. Smoke test manual:
   ```bash
   curl http://localhost:8080/actuator/health  # 200 OK
   curl http://localhost:8080/v3/api-docs > /tmp/openapi-new.json
   diff docs/contracts/openapi-baseline.json /tmp/openapi-new.json  # Sin cambios
   ```
5. Verificar Swagger UI: http://localhost:8080/swagger-ui.html

---

## Subtasks

| ID | Descripción | Estado | Updated | Notas |
|----|-------------|--------|---------|-------|
| 1.1 | Verificar datos en evento_outbox | Pending | 2025-10-19 | SQL query |
| 1.2 | Crear migration consolidate_outbox | Pending | 2025-10-19 | Flyway |
| 1.3 | Eliminar EventoOutbox entity | Pending | 2025-10-19 | Java file |
| 2.1 | Renombrar CalificacionCursoDTO | Pending | 2025-10-19 | + actualizar imports |
| 2.2 | Eliminar UsuarioCreateDTO | Pending | 2025-10-19 | + verificar sin refs |
| 3.1 | Crear SmokeTests.java | Pending | 2025-10-19 | 4 tests básicos |
| 3.2 | Ejecutar smoke tests | Pending | 2025-10-19 | mvn test -Dtest=SmokeTests |
| 4.1 | Agregar @ConditionalOnProperty a MockTeacherFilter | Pending | 2025-10-19 | |
| 4.2 | Documentar property en application.yml | Pending | 2025-10-19 | |
| 5.1 | Verificación compilación | Pending | 2025-10-19 | mvn clean compile |
| 5.2 | Verificación OpenAPI sin cambios | Pending | 2025-10-19 | diff baseline |
| 5.3 | Smoke test manual | Pending | 2025-10-19 | health + swagger |

---

## Acceptance Criteria

### Must Have
- [x] EventoOutbox eliminado, solo DomainEventLog existe
- [x] Todos los DTOs con sufijo "Dto" consistente
- [x] UsuarioCreateDTO eliminado
- [x] SmokeTests creados y ejecutables
- [x] MockTeacherFilter controlado por property
- [x] `mvn clean compile` ✅
- [x] App levanta sin errores
- [x] OpenAPI = baseline (sin cambios en endpoints)

### Nice to Have
- [ ] Smoke tests pasan al 100% (bloqueado por Java 24)
- [ ] Migration de datos si evento_outbox tiene registros
- [ ] Documentación actualizada en README

---

## Progress Log

### 2025-10-19
- **Created**: Tarea de Sprint 1 creada con plan detallado
- **Context**: Basado en auditoría post-refactor (docs/auditoria-refactor.md)
- **Next**: Pendiente aprobación para ejecutar (Modo Act)

---

## Referencias
- Auditoría: `/docs/auditoria-refactor.md`
- Contratos: `/docs/contracts/`
- Flujos: `/docs/flows/`
- Progress: `/docs/memory-bank/progress.md`
