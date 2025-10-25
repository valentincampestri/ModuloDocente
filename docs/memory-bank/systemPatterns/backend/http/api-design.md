# API Design (backend/http)

## Contexto/Problema
Necesidad de endpoints consistentes, predecibles y fáciles de consumir.

## Patrón (Solución)
Usar rutas orientadas a recursos con `.../me/...` para el sujeto actual y `/{courseId}` para operaciones de curso. Payloads validados y respuestas con códigos HTTP apropiados.

## Guía de implementación
- Convenciones de rutas y métodos; validación con Bean Validation.
- Respuestas coherentes (200/201/204/400/403/404/409) y errores estructurados.

## Trade-offs
- Más disciplina en contratos.

## Anti-patrones
- Sobrecargar un endpoint con múltiples responsabilidades.

