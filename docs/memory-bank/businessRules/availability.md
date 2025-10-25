# Availability — Reglas de Negocio

## Intención
Gestionar disponibilidad (franjas horarias) del docente.

## Fuentes
- Endpoints: `GET/PUT /teachers/me/availability`.

## Invariantes
- Las franjas no deben solaparse para un mismo día.
- Deben respetar formato de hora/fecha con zona horaria institucional.

## Reglas
- R1: `PUT` reemplaza el conjunto de franjas declaradas por el docente (upsert total). [A validar]
- R2: Validar que `start < end`, días válidos, y sin solapamientos.

## Ejemplos
- Edge: Dos franjas `09:00-11:00` y `10:30-12:00` el mismo día → 400.

## Criterios de aceptación
- Validaciones de integridad temporal; respuesta `200` refleja el estado actual.

## Métricas/Impacto
- % de solicitudes rechazadas por solapamientos (calidad de datos).

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/validation/request-validation.md`, `systemPatterns/backend/datetime/iso-8601.md`
- Tareas: —

