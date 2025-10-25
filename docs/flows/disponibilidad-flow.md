# Flujo: Disponibilidad Horaria (Availability)

## Arquitectura del Flujo

```
TeacherAvailabilityController → AvailabilityService → Repositories
```

## Endpoints

### 1. GET /teachers/me/availability
**Propósito**: Obtener bloques de disponibilidad del docente

**Flujo**:
1. `TeacherAvailabilityController.getAvailability()`
2. `AvailabilityService.getAvailability()`
3. Validaciones:
   - TeacherContext requiere docente autenticado
4. Queries:
   - `bloqueDisponibilidadRepository.findByDocenteId(teacherId)`
5. Lógica:
   - Mapear entidades a DTOs
   - Ordenar por día de semana y hora inicio
6. Response: `List<AvailabilityBlockDto>`

**Transaccionalidad**: @Transactional(readOnly = true)  
**Eventos**: Ninguno

---

### 2. PUT /teachers/me/availability
**Propósito**: Reemplazar completamente la disponibilidad del docente

**Flujo**:
1. `TeacherAvailabilityController.replaceAvailability(request)`
2. `AvailabilityService.replaceAvailability(request)`
3. Validaciones:
   - TeacherContext requiere docente autenticado
   - Bloques válidos: día de semana, hora inicio < hora fin
   - Sin solapamientos en el mismo día
4. Lógica:
   - **Borrar todos** los bloques existentes del docente
   - Crear nuevos bloques según request
5. Queries:
   - `bloqueDisponibilidadRepository.deleteByDocenteId(teacherId)`
   - `bloqueDisponibilidadRepository.saveAll(nuevos)`
6. Response: 204 No Content

**Transaccionalidad**: @Transactional  
**Eventos**: Ninguno

---

## Entidades Tocadas

1. **BloqueDisponibilidad** (tabla: `bloque_disponibilidad`)
   - Campos: id, docenteId, diaSemana (enum), horaInicio, horaFin, creadoEn, actualizadoEn
   - Enum: DayOfWeek {MONDAY, TUESDAY, ...}

---

## Excepciones de Negocio

| Código | Condición | HTTP Status |
|--------|-----------|-------------|
| UNAUTHORIZED | Docente no autenticado | 401 |
| INVALID_REQUEST | Hora inicio >= hora fin | 400 |
| INVALID_REQUEST | Bloques solapados | 400 |

---

## Mejoras Identificadas

### Críticas
1. ⚠️ **Operación destructiva sin confirmación**: DELETE ALL + INSERT es riesgoso
2. ⚠️ **Sin validación de solapamiento**: No se verifica si bloques se solapan
3. ⚠️ **Sin auditoría**: No registra quién/cuándo modificó disponibilidad

### Deseables
1. ℹ️ **Operación idempotente**: Usar UPSERT en lugar de DELETE ALL
2. ℹ️ **Validación de horarios**: ¿Son horarios laborales razonables?
3. ℹ️ **Evento de cambio**: Notificar cuando cambia disponibilidad (para backoffice)
4. ℹ️ **Logging**: Registrar cambios con before/after

---

## Tests Actuales
- **Ninguno**
- **Faltantes**: 
  - Test de reemplazo completo
  - Test de validación de solapamientos
  - Test de validación de horarios inválidos
