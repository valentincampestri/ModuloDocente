# Actuator (infra/observability)

## Contexto/Problema
Monitorear salud y métricas básicas del servicio.

## Patrón (Solución)
Habilitar Spring Boot Actuator para health/info/metrics y exponer endpoints seguros.

## Guía de implementación
- Dependencia `spring-boot-starter-actuator` y configuración de exposición.

## Trade-offs
- Superficie de endpoints; asegurar correctamente.

## Anti-patrones
- Exponer endpoints sensibles sin autenticación en entornos no locales.

