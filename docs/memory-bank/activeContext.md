# Active Context

## Foco actual
- **TASK-REFACTOR-001 COMPLETADA**: Refactor de arquitectura hexagonal light finalizado exitosamente. Aplicación funcional con nueva estructura de paquetes.

## Decisiones vigentes
- Estructura del Memory Bank ubicada en `docs/memory-bank/` siguiendo AGENTS.md.
- Endpoints de recursos auxiliares retornan saldo siempre presente como numero decimal (dos decimales, sin simbolo de moneda).

## Proximos pasos sugeridos
- Completar detalles en `projectbrief.md` (metricas) y `productContext.md` (priorizacion de casos).
- Validar version de Java objetivo (17 vs 21) y registrar decision.
- Registrar tareas iniciales en `tasks/` segun backlog.
- Completar/validar reglas creadas en `businessRules/` y patrones en `systemPatterns/` (estados, catalogos, TZ, idempotencia).
  - Confirmado: saldo de cuenta siempre disponible, sin manejo de retrocompatibilidad.

