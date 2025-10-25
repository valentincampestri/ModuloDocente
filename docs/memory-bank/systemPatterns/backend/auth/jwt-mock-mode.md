# JWT Mock Mode (backend/auth)

## Contexto/Problema
Necesidad de desarrollar/probar sin un Identity Provider real, manteniendo un flujo consistente de autenticación/autorización.

## Patrón (Solución)
Habilitar un modo mock de JWT controlado por propiedad (`portal.docente.jwt.mock-mode=true`) que toma identidad desde headers `X-Teacher-Id` y `X-Teacher-Roles`.

## Guía de implementación
- Condicionar un `AuthenticationFilter` a la propiedad de mock.
- Mapear headers a un `Authentication` con authorities equivalentes.
- Deshabilitar en entornos no-locales.

## Trade-offs
- No valida firmas/token reales; solo para local/dev.

## Anti-patrones
- Usar mock-mode en staging/prod.

