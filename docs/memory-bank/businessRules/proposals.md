# Proposals — Reglas de Negocio

## Intención
Permitir al docente crear y consultar propuestas (p. ej., cambios de horario/curso).

## Fuentes
- Endpoints: `GET/POST /teachers/me/proposals`.

## Invariantes
- Las propuestas pertenecen al docente autenticado.

## Reglas
- R1: `POST` crea una propuesta con estado inicial `PENDIENTE`. [A validar catálogo de estados]
- R2: `GET` lista propuestas del docente (opcionalmente filtrar por estado/fecha). [Sugerido]

## Ejemplos
- Happy: Crear propuesta y luego listar; aparece con estado `PENDIENTE`.

## Criterios de aceptación
- Validación de campos obligatorios de la propuesta.

## Métricas/Impacto
- Tiempo de ciclo desde creación a resolución (si aplica workflow futuro).

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/http/api-design.md`, `systemPatterns/backend/validation/request-validation.md`
- Tareas: —

