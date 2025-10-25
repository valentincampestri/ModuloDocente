# Contexto Técnico

## Stack y runtimes
- Lenguaje/Runtime: Java (Java 21 según `pom.xml`).
- Framework: Spring Boot 3.3.x (parent `spring-boot-starter-parent`).
- Build: Maven 3.9+.
- DB: PostgreSQL 13+ (driver `org.postgresql:postgresql`).
- Migraciones: Flyway (`flyway-core`, `flyway-database-postgresql`).
- Mensajería: RabbitMQ (starter AMQP; en local se simula la publicación).
- Documentación: springdoc OpenAPI + Swagger UI.
- Seguridad: Spring Security + Resource Server (OAuth2/JWT), con modo mock local.

## Configuración y environment
- Variables de entorno soportadas (ver `README.md`):
  - `PORTAL_DOCENTE_DB_URL`
  - `PORTAL_DOCENTE_DB_USERNAME`
  - `PORTAL_DOCENTE_DB_PASSWORD`
  - `PORTAL_DOCENTE_JWT_SECRET`
- Propiedad para mock de JWT en local: `portal.docente.jwt.mock-mode=true` (permitir `X-Teacher-Id` y `X-Teacher-Roles`).

## Observabilidad y utilidades
- Actuator habilitado para health/info/metrics básicos.
- Jackson JSR-310 para fechas (Java Time).

## Dependencias principales (pom.xml)
- Web/REST, Data JPA, Validation, Security, OAuth2 Resource Server, AMQP, Actuator.
- OpenAPI UI (springdoc), Flyway, PostgreSQL driver, JJWT.

## Entornos
- Local: base de datos local `jdbc:postgresql://localhost:5432/campusconnect`, seed inicial vía Flyway.
- Otros (stage/prod): no definidos aquí.

## Preguntas abiertas
- README menciona Java 17, mientras `pom.xml` fija `<java.version>21</java.version>`. Confirmar versión objetivo del proyecto.

