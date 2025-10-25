# Auth — Reglas de Negocio

## Intención
Definir el acceso a recursos del docente y el modo de autenticación/identidad en local.

## Fuentes
- README (`Autenticación mock`), endpoints `GET /teachers/me`, `.../me/courses` y demás rutas `.../me/...`.

## Invariantes
- Un docente solo accede a sus propios recursos (identidad del sujeto = docente autenticado).
- En local, puede activarse modo mock de JWT para simplificar autenticación.

## Reglas
- R1: En endpoints `.../me/...`, el sujeto es el docente autenticado; no se aceptan IDs arbitrarios para suplantar identidad.
- R2: En endpoints que usan `/{courseId}`, validar que el curso pertenece/lista al docente autenticado.
- R3: En modo mock, encabezados `X-Teacher-Id` y `X-Teacher-Roles` representan la identidad y sus permisos.

## Ejemplos
- Happy: `GET /teachers/me` retorna el perfil del docente 1000 si `X-Teacher-Id: 1000` (mock).
- Edge: `GET /teaching/courses/9999/assessments` debe rechazar si 9999 no está en cursos del docente.

## Criterios de aceptación
- Rechazar con 403 cuando el docente intenta acceder a curso/registro ajeno.
- En mock-mode, la identidad proviene de los headers; fuera de mock-mode, del JWT.

## Métricas/Impacto
- % de accesos 403 correctos ante intentos no autorizados.

## Relación con Patrones/Tareas
- Patrones: `systemPatterns/backend/auth/jwt-mock-mode.md`, `systemPatterns/backend/auth/resource-authorization.md`
- Tareas: —

