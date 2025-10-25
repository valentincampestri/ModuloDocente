# Flyway Migrations (data/flyway)

## Contexto/Problema
Mantener el esquema y datos semilla versionados y reproducibles.

## Patrón (Solución)
Usar migraciones Flyway con convención `V{version}__{descripcion}.sql` para cambios y `R__` para repeatables si aplican.

## Guía de implementación
- Scripts en `src/main/resources/db/migration`.
- Incluir datos semilla mínimos (docente demo) en migraciones.

## Trade-offs
- Cambios destructivos requieren estrategias de despliegue cuidadosas.

## Anti-patrones
- Editar tablas manualmente fuera de migraciones.

