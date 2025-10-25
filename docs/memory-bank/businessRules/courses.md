# Courses — Reglas de Negocio

## Intención
Listar y consultar cursos del docente, con datos necesarios para otros flujos.

## Fuentes
- Endpoints: `GET /teachers/me/courses?period=...`, `GET /teaching/courses/{courseId}`, `/roster`.

## Invariantes
- Un curso listado debe ser realmente dictado por el docente autenticado en el período consultado.
- El roster pertenece al curso consultado y está visible al docente del curso.

## Reglas
- R1: Filtrar por período cuando se provea `period` (formato a definir, p. ej., `YYYYQ{1-4}`).
- R2: `/{courseId}` y `/roster` deben validar pertenencia del curso al docente.

## Ejemplos
- Happy: `GET /teachers/me/courses?period=2025Q1` devuelve solo cursos del Q1 2025 del docente.
- Edge: Consultar roster de curso ajeno responde 403.

## Criterios de aceptación
- Listado consistente con filtros de período y pertenencia.

## Métricas/Impacto
- Latencia p95 del listado de cursos.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/http/api-design.md`
- Tareas: —

