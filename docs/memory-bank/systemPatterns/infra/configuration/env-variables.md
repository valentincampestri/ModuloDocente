# Environment Variables (infra/configuration)

## Contexto/Problema
Configurar credenciales y parámetros sensibles por entorno.

## Patrón (Solución)
Leer variables de entorno para DB y JWT secret, con valores por defecto razonables solo en local.

## Guía de implementación
- Variables: `PORTAL_DOCENTE_DB_URL`, `PORTAL_DOCENTE_DB_USERNAME`, `PORTAL_DOCENTE_DB_PASSWORD`, `PORTAL_DOCENTE_JWT_SECRET`.
- Documentar en README y en OpenAPI si afecta.

## Trade-offs
- Parámetros faltantes deben fallar rápido en arranque.

## Anti-patrones
- Hardcodear secretos en código o perfiles compartidos.

