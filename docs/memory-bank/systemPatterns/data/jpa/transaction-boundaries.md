# JPA Transaction Boundaries (data/jpa)

## Contexto/Problema
Asegurar consistencia en operaciones que afectan múltiples entidades (asistencia, publicación, actas).

## Patrón (Solución)
Definir límites transaccionales en servicios de aplicación; evitar operaciones parciales.

## Guía de implementación
- Métodos `@Transactional` en servicios coordinadores.
- Considerar locking/optimistic locking para conflictos.

## Trade-offs
- Transacciones largas pueden afectar contención.

## Anti-patrones
- Abrir/cerrar transacciones en controladores sin orquestación de dominio.

