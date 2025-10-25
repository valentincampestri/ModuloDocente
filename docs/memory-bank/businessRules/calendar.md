# Calendar — Reglas de Negocio

## Intención
Proveer calendario del docente (clases, eventos relevantes).

## Fuentes
- Endpoint: `GET /teachers/me/calendar`.

## Invariantes
- Los eventos retornados pertenecen al docente autenticado.

## Reglas
- R1: Formato estándar de fecha/hora (ISO-8601) y TZ institucional.
- R2: Opcionalmente admitir filtros por rango temporal. [Sugerido]

## Criterios de aceptación
- Fechas serializadas consistentemente; eventos sin superposición lógica contradictoria.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/datetime/iso-8601.md`
- Tareas: —

