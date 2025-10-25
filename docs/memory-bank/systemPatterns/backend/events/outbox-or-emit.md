# Eventos: Emisión/Outbox (backend/events)

## Contexto/Problema
Publicaciones pueden generar notificaciones/eventos; riesgo de inconsistencias si falla la emisión.

## Patrón (Solución)
Acoplar efectos a transacciones o usar patrón outbox cuando se requiera robustez. En este proyecto, la publicación hacia RabbitMQ puede simularse en local.

## Guía de implementación
- En local: simular `convertAndSend` sin dependencia estricta del broker.
- En real: considerar outbox/confirmations.

## Trade-offs
- Complejidad operacional del outbox.

## Anti-patrones
- Publicar fuera de cualquier control transaccional sin consideraciones de retry.

