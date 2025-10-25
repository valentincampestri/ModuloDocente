# Attendance — Reglas de Negocio

## Intención
Registrar y consultar asistencia por curso y fecha/rango de fechas.

## Fuentes
- Endpoints: `GET/PUT /teaching/courses/{courseId}/attendance/{date}` y `GET /teaching/courses/{courseId}/attendance?from=&to=`.

## Invariantes
- La fecha `date` debe ser válida y en la zona horaria institucional (definir TZ; ver patrones de fecha/hora).
- Solo el docente del curso puede registrar/editar asistencia del curso.
- El estado por alumno es uno de: `PRESENTE`, `AUSENTE`, `JUSTIFICADO` (con notas opcionales). [Validar catálogo]

## Reglas
- R1: `PUT .../{date}` recibe el estado de asistencia para cada alumno del roster del curso en esa fecha.
- R2: Las consultas por rango deben devolver registros existentes, sin inventar datos faltantes.
- R3: Ediciones posteriores deben sobrescribir el registro del mismo curso-fecha-alumno manteniendo audit trail nivel técnico (DB). [Sugerido]

## Ejemplos
- Happy: Registrar asistencia del curso 2000 para `2025-10-10`.
- Edge: Fecha fuera de rango del curso o con formato inválido → 400.

## Criterios de aceptación
- Validación de formato de fecha ISO-8601.
- 403 si el curso no pertenece al docente.

## Métricas/Impacto
- % de registros de asistencia consistentes (curso-fecha-alumno únicos).

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/datetime/iso-8601.md`, `systemPatterns/backend/validation/request-validation.md`
- Tareas: —

