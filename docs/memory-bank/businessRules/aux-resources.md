# Aux Resources - Reglas de Negocio

## Intencion
Exponer recursos auxiliares mockeados para el docente: cuenta, comedor, tienda.

## Fuentes
- Endpoints: `GET /teachers/me/account/balance`, `GET /teachers/me/canteen/reservations` (y `:export`), `GET /teachers/me/store/orders` (y `:export`).

## Invariantes
- Los datos son mock en local; no requieren integracion real.
- Todo docente tiene un saldo disponible; no se contemplan respuestas vacias ni retrocompatibilidad.

## Reglas
- R1: `GET /teachers/me/account/balance` retorna siempre una respuesta con numero decimal (dos decimales) sin simbolo de moneda.
- R2: Los endpoints `:export` generan salida descargable (p. ej., CSV) del mismo conjunto de datos listados. [Sugerido]
- R3: Datos filtrables por rango temporal si aplica. [Sugerido]

## Criterios de aceptacion
- Endpoints de balance responden siempre con `200` y payload `{ "balance": <decimal con dos decimales> }`.
- `:export` retorna contenido descargable con encabezados/encoding correctos.

## Relacion con Patrones/Tareas
- Patrones: `systemPatterns/backend/exports/csv-or-doc-export.md`, `systemPatterns/backend/http/api-design.md`
- Tareas: -

