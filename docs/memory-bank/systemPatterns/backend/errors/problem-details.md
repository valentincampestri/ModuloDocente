# Problem Details (backend/errors)

## Contexto/Problema
Estandarizar errores para clientes.

## Patrón (Solución)
Retornar errores en formato tipo `problem+json` (RFC 7807) o estructura consistente con `type`, `title`, `status`, `detail`.

## Guía de implementación
- Controladores de excepción global que mapeen excepciones a la estructura.

## Trade-offs
- Trabajo inicial de mapeo de errores.

## Anti-patrones
- Mensajes genéricos sin contexto ni códigos adecuados.

