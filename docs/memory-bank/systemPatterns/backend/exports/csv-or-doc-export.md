# Export (CSV/Doc) (backend/exports)

## Contexto/Problema
Requerimiento de exportar listados (reserva comedor, pedidos tienda, actas) en formatos descargables.

## Patrón (Solución)
Generar CSV/Doc a partir de las mismas consultas del listado, controlando encoding y encabezados HTTP.

## Guía de implementación
- Reutilizar servicios de consulta y formatear en writer/stream.
- `Content-Type` y `Content-Disposition` adecuados.

## Trade-offs
- Tamaño de archivos y memoria; preferir streaming.

## Anti-patrones
- Duplicar lógica de consulta en rutas de export.

