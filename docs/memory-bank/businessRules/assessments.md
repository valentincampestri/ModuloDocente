# Assessments — Reglas de Negocio

## Intención
Gestionar evaluaciones del curso, carga de calificaciones y publicación.

## Fuentes
- Endpoints: `GET /teaching/courses/{courseId}/assessments`, `PUT /teaching/assessments/{assessmentId}/grades`, `POST /teaching/assessments/{assessmentId}:publish`.

## Invariantes
- Solo el docente del curso puede actualizar notas o publicar una evaluación.
- Publicar una evaluación debe ser una operación idempotente. [Sugerido]

## Reglas
- R1: `PUT .../grades` permite carga/actualización de calificaciones por alumno para una evaluación.
- R2: `POST ...:publish` cambia el estado de la evaluación a `PUBLICADA` y emite efectos secundarios (notificaciones/eventos) si corresponde. [Sugerido]
- R3: Una evaluación `PUBLICADA` no acepta cambios de notas, salvo mecanismos explícitos (p. ej., recálculo o rectificación). [A validar]

## Ejemplos
- Happy: Cargar notas y luego publicar; repetir `:publish` no duplica efectos.
- Edge: Intentar publicar por un docente no asignado al curso → 403.

## Criterios de aceptación
- Validación de payload de notas por alumno (ID alumno válido, nota en rango permitido).
- `:publish` retorna éxito repetido sin duplicar (idempotencia).

## Métricas/Impacto
- Tasa de éxitos en publicación sin duplicación.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/idempotency/publish-actions.md`, `systemPatterns/backend/validation/request-validation.md`, `systemPatterns/backend/events/outbox-or-emit.md`
- Tareas: —

