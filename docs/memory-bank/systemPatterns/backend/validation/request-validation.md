# Request Validation (backend/validation)

## Contexto/Problema
Validar entradas (fechas, rangos, catálogos, formatos) para mantener integridad.

## Patrón (Solución)
Bean Validation (JSR-380) con anotaciones en DTOs y validaciones personalizadas donde aplique.

## Guía de implementación
- Anotar DTOs, validar fechas ISO-8601, ranges `start < end`, catálogos (`enum`).
- Mensajes de error consistentes.

## Trade-offs
- Más trabajo en DTOs.

## Anti-patrones
- Aceptar payloads ambiguos o silenciosamente corregir datos.

