# System Patterns — Índice

## Cómo usar
- Buscar por capa o etiqueta.
- Cada patrón detalla problema, solución y trade-offs.
- Enlazar desde tareas a la ancla del patrón correspondiente.

## Etiquetas sugeridas
- auth, validation, idempotency, events, exports, datetime, observability, configuration, data, jpa

## TOC por capa (entradas creadas)
- [backend]
  - auth: `backend/auth/jwt-mock-mode.md`, `backend/auth/resource-authorization.md`
  - http: `backend/http/api-design.md`
  - errors: `backend/errors/problem-details.md`
  - validation: `backend/validation/request-validation.md`
  - idempotency: `backend/idempotency/publish-actions.md`
  - events: `backend/events/outbox-or-emit.md`
  - datetime: `backend/datetime/iso-8601.md`
  - exports: `backend/exports/csv-or-doc-export.md`
- [data]
  - flyway: `data/flyway/versioned-migrations.md`
  - jpa: `data/jpa/transaction-boundaries.md`
- [infra]
  - observability: `infra/observability/actuator.md`
  - configuration: `infra/configuration/env-variables.md`
- [frontend]
  - (no aplica en este módulo)
- [ops]
  - (pendiente)
