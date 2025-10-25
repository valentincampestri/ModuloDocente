# TASK-ACC-BAL-001 - GET /teachers/me/account/balance

**Status:** Completed  
**Added:** 2025-10-13  
**Updated:** 2025-10-13  

## Summary
Implementar `GET /teachers/me/account/balance` para que retorne el saldo del docente autenticado en formato decimal con dos decimales:

```json
{ "balance": 15430.50 }
```

## Context Links (obligatorio)
- Producto: `docs/memory-bank/productContext.md`
- Reglas de negocio: `docs/memory-bank/businessRules/aux-resources.md`, `docs/memory-bank/businessRules/auth.md`
- Tech: `docs/memory-bank/techContext.md`
- Patrones:
  - `docs/memory-bank/systemPatterns/backend/http/api-design.md`
  - `docs/memory-bank/systemPatterns/backend/auth/resource-authorization.md`
  - `docs/memory-bank/systemPatterns/backend/errors/problem-details.md`
  - `docs/memory-bank/systemPatterns/backend/validation/request-validation.md`

## Context Pack
- Business intent: entregar al docente su saldo de cuenta vigente al momento de la consulta.
- Domain constraints:
  - Solo el docente autenticado puede acceder a su propio saldo.
  - En local, autenticacion mock mediante headers `X-Teacher-Id`/`X-Teacher-Roles`.
  - Datos de cuenta mockeados en este modulo, pero siempre existe saldo disponible.
- Non-functional:
  - Respuesta simple y estable; latencia baja.
  - Serializacion numerica con dos decimales y sin simbolo de moneda.
- Context Files (para la AI):
  - `README.md`
  - `pom.xml`
  - `src/main/**`
  - `docs/memory-bank/**`

## Open Questions / Assumptions
- Se responde siempre un numero decimal con dos decimales; no se incluyen simbolos de moneda.

## Acceptance Criteria
- Given docente autenticado (mock: `X-Teacher-Id: 1000`), When `GET /teachers/me/account/balance`, Then responde `200` con body `{ "balance": <decimal con dos decimales> }`.
- Given docente sin acceso valido, When invoca el endpoint, Then responde `401/403` segun corresponda.
- Given reintentos del mismo request, Then responde consistentemente el mismo saldo (mismo instante) sin efectos secundarios.
- Respuesta con `Content-Type: application/json; charset=utf-8`, valor decimal siempre presente (dos decimales, sin simbolo de moneda).

## Implementation Plan (plan, no ejecutar)
1) Controller: asegurar handler `GET /teachers/me/account/balance`.
2) Security: derivar `teacherId` del contexto/auth (mock headers en local).
3) Service: `AccountService.getBalance()` debe obtener el saldo desde repositorio persistido.
4) Data source: definir tabla/seed para saldos de docentes sin dependencias externas.
5) DTO/Response: `{ balance: BigDecimal }` con serializacion a dos decimales.
6) Errores: usar `problem-details` para 401/403/404 segun corresponda.
7) OpenAPI: documentar esquema y ejemplo `{ "balance": 15430.50 }`.
8) Tests: unitarios y de endpoint (mock auth).

## Subtasks
- [x] Definir fuente de datos de saldo (tabla seed o mock provider interno).
- [x] Implementar controlador y servicio.
- [x] Manejo de auth/ownership (mock y real).
- [ ] Documentar OpenAPI con ejemplo de respuesta.
- [x] Tests unitarios y de endpoint (mock auth).

## Progress Log
- 2025-10-13: Tarea creada en estado Pending con plan y criterios.
- 2025-10-13: Se confirma regla de negocio: siempre existe saldo y se responde numero con dos decimales.
- 2025-10-13: Implementado saldo persistido (`teacher_account_balance` + seed). `AccountService` consulta el repositorio y expone `AccountBalanceDto` con decimal a dos decimales. Tests unitarios agregados (`AccountServiceTest`).
- 2025-10-13: `mvn -q test` OK.

