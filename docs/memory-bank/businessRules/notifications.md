# Notifications — Reglas de Negocio

## Intención
Listar notificaciones del docente y marcarlas como leídas.

## Fuentes
- Endpoints: `GET /teachers/me/notifications`, `POST /teachers/me/notifications/{id}:read`.

## Invariantes
- Las notificaciones pertenecen al docente autenticado.

## Reglas
- R1: `:read` marca una notificación como leída; operación idempotente.
- R2: `GET` puede soportar filtros (leídas/no leídas, rango de fechas). [Sugerido]

## Ejemplos
- Happy: Marcar como leída dos veces → mismo resultado, sin error.

## Criterios de aceptación
- Idempotencia en `:read` y 404 si la notificación no existe/ajena.

## Métricas/Impacto
- Tasa de notificaciones leídas por período.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/idempotency/publish-actions.md`, `systemPatterns/backend/http/api-design.md`
- Tareas: —

