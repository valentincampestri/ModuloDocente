# Documentación - Portal Docente

## 📚 Índice de Documentación

### Memory Bank (Gestión de Proyecto)
📂 **`memory-bank/`**
- `projectbrief.md` - Visión, alcance, objetivos
- `productContext.md` - Problema de usuario, casos de uso
- `techContext.md` - Stack técnico, dependencias
- `activeContext.md` - Foco actual, decisiones vigentes
- `progress.md` - Historial de entregas y cambios
- `businessRules/` - Reglas de negocio por dominio
- `systemPatterns/` - Patrones técnicos por capa
- `tasks/` - Tareas atómicas con contexto completo

### Contratos API (Baseline)
📂 **`contracts/`**
- `openapi-baseline.json` - Especificación OpenAPI congelada
- `events-baseline.md` - Eventos RabbitMQ publicados (routing keys + payloads)
- `dtos-baseline.md` - DTOs públicos mapeados a endpoints

### Flujos de Negocio
📂 **`flows/`**
- `asistencia-flow.md` - Flujo completo de asistencia (endpoints, servicios, repos, eventos)
- `notas-flow.md` - Flujo completo de notas/evaluaciones
- `disponibilidad-flow.md` - Flujo de disponibilidad horaria
- `actas-flow.md` - Flujo de cierre de actas

### Auditoría y Mejoras
📄 **`auditoria-refactor.md`**
- Hallazgos críticos, importantes y deseables
- Plan de acción por sprints
- Métricas del sistema
- Criterios de éxito

---

## 🚀 Quick Start

### Para Nuevos Desarrolladores
1. Lee `memory-bank/projectbrief.md` y `productContext.md`
2. Revisa `techContext.md` para entender el stack
3. Consulta `contracts/dtos-baseline.md` para endpoints disponibles
4. Lee el flujo del módulo que vas a trabajar en `flows/`

### Para Auditoría/Refactor
1. Revisa `auditoria-refactor.md` para hallazgos consolidados
2. Consulta contratos baseline antes de tocar endpoints
3. Verifica flujos documentados para entender impacto de cambios
4. Actualiza `memory-bank/progress.md` con decisiones

### Para Agregar Nueva Funcionalidad
1. Crea tarea en `memory-bank/tasks/` siguiendo plantilla
2. Documenta reglas de negocio en `memory-bank/businessRules/`
3. Si aplica, documenta patrón técnico en `memory-bank/systemPatterns/`
4. Actualiza contrato en `contracts/` si cambia API pública
5. Crea/actualiza flujo en `flows/` si es módulo nuevo

---

## 📋 Convenciones

### Contratos (Congelados)
- **NO modificar** sin actualizar baseline
- Cualquier cambio en endpoint/DTO/evento debe reflejarse en `/contracts/`
- Usar `@JsonProperty` si renombras DTOs internamente

### Flujos
- Formato: Controller → Service → Repositories → Eventos
- Incluir: Validaciones, transacciones, queries, exceptions
- Marcar: Mejoras identificadas por severidad

### Memory Bank
- Seguir estructura y convenciones de `AGENTS.md`
- Una tarea por archivo en `tasks/`
- Actualizar `progress.md` después de cada entrega
- Link cruzado: reglas ↔ patrones ↔ tareas

---

## 🔍 Búsqueda Rápida

### ¿Qué endpoints expone el sistema?
→ `contracts/dtos-baseline.md`

### ¿Qué eventos se publican?
→ `contracts/events-baseline.md`

### ¿Cómo funciona el flujo de asistencia?
→ `flows/asistencia-flow.md`

### ¿Qué mejoras están pendientes?
→ `auditoria-refactor.md` (sección: Plan de Acción)

### ¿Cuál es el estado actual del proyecto?
→ `memory-bank/progress.md` + `memory-bank/activeContext.md`

### ¿Qué reglas de negocio rigen las actas?
→ `memory-bank/businessRules/actas.md` (pendiente crear según hallazgos)

---

## 📊 Estado del Sistema (2025-10-19)

### Arquitectura
- ✅ Hexagonal light implementada
- ✅ 17 repositorios JPA
- ✅ 12 controladores REST
- ✅ 10 servicios de orquestación
- ✅ 2 event publishers (Rabbit + Mock)
- ⚠️ 6 puertos declarados sin implementación

### Cobertura
- Tests unitarios: 3
- Tests integración: 0
- Cobertura: <5%

### Deuda Técnica
- 11 hallazgos críticos
- 8 hallazgos importantes
- 15 hallazgos deseables

---

## 🎯 Próximos Pasos

Ver plan detallado en `auditoria-refactor.md` → Sección "Plan de Acción Recomendado"

**Sprint 1 (Prioridad):**
1. Unificar outbox (eliminar duplicados)
2. Estandarizar nomenclatura DTOs
3. Crear smoke tests
4. Configurar MockTeacherFilter

---

**Mantenido por**: Equipo Portal Docente  
**Última actualización**: 2025-10-19
