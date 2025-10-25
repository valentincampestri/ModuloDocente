# Resource Authorization (backend/auth)

## Contexto/Problema
Restringir acceso a recursos a su dueño (docente) y a cursos asignados.

## Patrón (Solución)
Autorización por ownership y pertenencia de curso: verificar que `courseId` pertenezca al docente autenticado en consultas/mutaciones.

## Guía de implementación
- Servicio que resuelva cursos del docente desde la DB.
- Anotaciones/guards o checks explícitos en cada caso de uso.

## Trade-offs
- Consultas adicionales de verificación.

## Anti-patrones
- Confiar solo en el cliente para el `teacherId`.

