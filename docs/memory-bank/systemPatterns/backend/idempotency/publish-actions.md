# Publish Actions (backend/idempotency)

## Contexto/Problema
Publicaciones (notas, actas) pueden recibir reintentos; se requiere no duplicar efectos.

## Patrón (Solución)
Hacer `:publish` idempotente: si ya está en estado publicado/confirmado, retornar éxito sin repetir efectos.

## Guía de implementación
- Chequear estado previo antes de ejecutar efectos.
- Opcional: llaves de idempotencia si aplica (no requerido si el estado es suficiente).

## Trade-offs
- Complejidad en manejo de estados.

## Anti-patrones
- Disparar side-effects en cada llamada sin chequear estado actual.

