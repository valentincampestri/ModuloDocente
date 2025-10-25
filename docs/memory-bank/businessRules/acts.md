# Acts — Reglas de Negocio

## Intención
Generar, previsualizar y confirmar actas de calificaciones por curso.

## Fuentes
- Endpoints: `GET /teaching/courses/{courseId}/acts`, `/acts:preview`, `POST /acts:confirm`.

## Invariantes
- Solo el docente del curso puede generar/confirmar actas para ese curso.
- La confirmación de acta cierra el ciclo y deja trazabilidad. [Sugerido]

## Reglas
- R1: `.../acts` lista actas existentes del curso (estado, período, fecha de emisión).
- R2: `.../acts:preview` genera un documento/resumen previo, sin efectos persistentes definitivos.
- R3: `POST .../acts:confirm` persiste el acta final y la marca como confirmada; operación idempotente. [Sugerido]

## Ejemplos
- Happy: Previsualizar y luego confirmar acta; reintentar confirmación no duplica.
- Edge: Confirmar sin tener calificaciones requeridas → 400/409. [A validar]

## Criterios de aceptación
- Acta confirmada aparece en el listado con estado `CONFIRMADA`.
- Idempotencia en `:confirm`.

## Métricas/Impacto
- Cantidad de actas confirmadas por período; tasa de reintentos exitosos.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/idempotency/publish-actions.md`, `systemPatterns/backend/exports/csv-or-doc-export.md`
- Tareas: —

