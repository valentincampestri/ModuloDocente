# Contexto de Producto

## Problema a resolver
Permitir que docentes gestionen su actividad académica desde el Portal Docente mediante una API única: visualizar cursos y calendario, administrar asistencia, cargar y publicar calificaciones, emitir actas, gestionar disponibilidad y propuestas, y consultar recursos auxiliares (cuenta, comedor, tienda) en modo mock local.

## Usuarios y stakeholders
- Docentes (usuarios principales)
- Área académica y administración (consumidores indirectos de reportes/actas)

## Casos de uso (alto nivel)
- Autodescubrimiento de docente y sus cursos: `GET /teachers/me`, `GET /teachers/me/courses`.
- Disponibilidad y propuestas: `GET/PUT /teachers/me/availability`, `GET/POST /teachers/me/proposals`.
- Asistencia por curso y fecha/rango: `GET/PUT /teaching/courses/{courseId}/attendance/{date}`, `GET /teaching/courses/{courseId}/attendance?from=&to=`.
- Evaluaciones y notas: `GET /teaching/courses/{courseId}/assessments`, `PUT /teaching/assessments/{assessmentId}/grades`, `POST /teaching/assessments/{assessmentId}:publish`.
- Actas: `GET /teaching/courses/{courseId}/acts`, `/acts:preview`, `POST /acts:confirm`.
- Notificaciones y calendario: `GET /teachers/me/notifications`, `POST /teachers/me/notifications/{id}:read`, `GET /teachers/me/calendar`.
- Recursos mock: `GET /teachers/me/account/balance`, `GET /teachers/me/canteen/reservations`, `GET /teachers/me/store/orders`.

## Experiencia esperada
- API consistente y documentada (Swagger UI), con respuestas predecibles y validación de entrada.
- Flujos CRUD sencillos, con estados claros para publicaciones y confirmaciones (p. ej., notas publicadas, acta confirmada).

