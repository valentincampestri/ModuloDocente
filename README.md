# CampusConnect - Módulo Docentes

Backend Spring Boot que expone la API del Portal Docente, con lógica de asistencia, calificaciones, actas, disponibilidad, propuestas y recursos de cuenta/comedor/tienda mockeados.

## Requisitos

- Java 17
- Maven 3.9+
- PostgreSQL 13+ (por defecto usa `jdbc:postgresql://localhost:5432/campusconnect`)
- RabbitMQ (solo se simula la publicación, no es obligatorio para correr en local)

## Configuración

Las variables sensibles pueden configurarse vía variables de entorno:

- `PORTAL_DOCENTE_DB_URL`
- `PORTAL_DOCENTE_DB_USERNAME`
- `PORTAL_DOCENTE_DB_PASSWORD`
- `PORTAL_DOCENTE_JWT_SECRET`

Por defecto se habilita modo mock de JWT (`portal.docente.jwt.mock-mode=true`) que permite usar encabezados `X-Teacher-Id` y `X-Teacher-Roles` para autenticarse en local sin token.

## Migraciones

Se utilizan migraciones Flyway (scripts en `src/main/resources/db/migration`). La primera crea el esquema completo y datos semilla para el docente demo `docente@campusconnect.edu`.

## Ejecución

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080` y la documentación en `http://localhost:8080/swagger-ui.html`.

## Endpoints clave

- `GET /teachers/me`
- `GET /teachers/me/courses?period=2025Q1`
- `GET/PUT /teachers/me/availability`
- `GET/POST /teachers/me/proposals`
- `GET /teachers/me/calendar`
- `GET /teachers/me/notifications`, `POST /teachers/me/notifications/{id}:read`
- `GET /teaching/courses/{courseId}` y `/roster`
- `GET/PUT /teaching/courses/{courseId}/attendance/{date}`
- `GET /teaching/courses/{courseId}/attendance?from=&to=`
- `GET /teaching/courses/{courseId}/assessments`
- `PUT /teaching/assessments/{assessmentId}/grades`
- `POST /teaching/assessments/{assessmentId}:publish`
- `GET /teaching/courses/{courseId}/acts`, `/acts:preview`, `POST /acts:confirm`
- `GET /teachers/me/account/balance`
- `GET /teachers/me/canteen/reservations` (y `:export`)
- `GET /teachers/me/store/orders` (y `:export`)

## Autenticación mock

Enviar encabezado:

```
X-Teacher-Id: 1000
X-Teacher-Roles: TITULAR
```

La seed incluye curso `2000` para probar todos los escenarios.
