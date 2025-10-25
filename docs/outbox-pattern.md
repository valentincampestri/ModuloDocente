# Patrón Outbox - Documentación

## Descripción

El patrón Outbox garantiza la consistencia entre operaciones de base de datos y la publicación de eventos a un sistema de mensajería (RabbitMQ). Los eventos se guardan en una tabla de base de datos como parte de la misma transacción de negocio, y luego un proceso asíncrono los publica al broker de mensajes.

## Arquitectura

La implementación sigue una arquitectura hexagonal (ports & adapters):

```
┌─────────────────────────────────────────────────────────────┐
│                        Domain Layer                          │
│  ┌──────────────────────┐    ┌──────────────────────────┐  │
│  │ DomainEventLog       │    │ DomainEventPublisher     │  │
│  │ (Entity)             │    │ (Port)                   │  │
│  └──────────────────────┘    └──────────────────────────┘  │
│  ┌──────────────────────┐                                   │
│  │ EventEnvelope        │                                   │
│  │ (Value Object)       │                                   │
│  └──────────────────────┘                                   │
└─────────────────────────────────────────────────────────────┘
                              ▲
                              │
┌─────────────────────────────┼───────────────────────────────┐
│                   Application Layer                          │
│  ┌──────────────────────────┴────────────────────────────┐  │
│  │ OutboxService (Port)                                  │  │
│  └──────────────────────────┬────────────────────────────┘  │
│                              │                               │
│  ┌──────────────────────────▼────────────────────────────┐  │
│  │ OutboxServiceImpl                                     │  │
│  │ - Guarda eventos en BD                                │  │
│  │ - Procesa eventos pendientes                          │  │
│  │ - Maneja reintentos                                   │  │
│  │ - Limpia eventos antiguos                             │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              ▲
                              │
┌─────────────────────────────┼───────────────────────────────┐
│                  Infrastructure Layer                        │
│  ┌──────────────────────────┴────────────────────────────┐  │
│  │ DomainEventLogRepository (JPA)                        │  │
│  └───────────────────────────────────────────────────────┘  │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ RabbitDomainEventPublisher (Adapter)                  │  │
│  └───────────────────────────────────────────────────────┘  │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ MockDomainEventPublisher (Adapter para tests)         │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## Componentes

### Domain Layer

- **DomainEventLog**: Entidad JPA que representa un evento almacenado en la tabla outbox
- **DomainEventPublisher**: Puerto que define el contrato para publicar eventos
- **EventEnvelope**: Wrapper genérico que contiene el evento y sus metadatos

### Application Layer

- **OutboxService**: Puerto que define las operaciones del servicio outbox
- **OutboxServiceImpl**: Implementación que maneja la lógica de negocio
- **EventPublishingException**: Excepción específica para errores de publicación

### Infrastructure Layer

- **DomainEventLogRepository**: Repositorio JPA para operaciones de BD
- **RabbitDomainEventPublisher**: Implementación para publicar en RabbitMQ
- **MockDomainEventPublisher**: Implementación mock para testing
- **OutboxConfig**: Configuración del sistema outbox
- **OutboxHealthIndicator**: Health check para monitoreo

## Uso

### 1. Publicar un Evento Simple

```java
@Service
@RequiredArgsConstructor
public class AttendanceService {
    
    private final OutboxService outboxService;
    
    public void recordAttendance(Long studentId, Long courseId) {
        // Lógica de negocio...
        
        // Publicar evento
        AttendanceRecordedEvent event = new AttendanceRecordedEvent(studentId, courseId);
        String eventId = outboxService.saveForPublishing(
            "attendance.recorded",
            event
        );
        
        log.info("Evento guardado con ID: {}", eventId);
    }
}
```

### 2. Publicar un Evento con Metadatos

```java
@Service
@RequiredArgsConstructor
public class GradeService {
    
    private final OutboxService outboxService;
    
    public void publishGrade(Long studentId, Long courseId, Double grade) {
        // Lógica de negocio...
        
        // Preparar metadatos
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("priority", "high");
        attributes.put("source", "grade-service");
        
        // Publicar evento con correlación
        GradePublishedEvent event = new GradePublishedEvent(studentId, courseId, grade);
        String eventId = outboxService.saveForPublishing(
            "grade.published",
            event,
            UUID.randomUUID().toString(), // correlationId
            attributes
        );
    }
}
```

### 3. Consultar Estado de Eventos

```java
@Service
@RequiredArgsConstructor
public class OutboxMonitoringService {
    
    private final OutboxService outboxService;
    
    public OutboxStatus getStatus() {
        long pending = outboxService.getPendingEventsCount();
        long failed = outboxService.getFailedEventsCount();
        
        return new OutboxStatus(pending, failed);
    }
}
```

## Configuración

### application-outbox.yml

```yaml
app:
  outbox:
    # Tamaño del lote para procesamiento
    batch-size: 50
    
    # Frecuencia de procesamiento (ms)
    processing-rate: 5000
    
    # Retraso inicial (ms)
    initial-delay: 10000
    
    # Reintentos
    max-retry-attempts: 3
    retry-delay: 5000
    
    # Retención de eventos procesados
    retention-days: 30
    cleanup-time: "01:00"
    
    # Habilitar/deshabilitar
    enabled: true
    cleanup-enabled: true
```

### Propiedades

- **batch-size**: Número de eventos a procesar en cada ciclo
- **processing-rate**: Intervalo entre ejecuciones del procesador (milisegundos)
- **initial-delay**: Tiempo de espera antes del primer procesamiento
- **max-retry-attempts**: Número máximo de reintentos antes de marcar como fallido
- **retry-delay**: Tiempo entre reintentos (milisegundos)
- **retention-days**: Días que se conservan los eventos procesados
- **cleanup-time**: Hora del día para ejecutar la limpieza (formato HH:mm)
- **enabled**: Habilita/deshabilita el procesamiento
- **cleanup-enabled**: Habilita/deshabilita la limpieza automática

## Flujo de Procesamiento

1. **Guardar Evento**: El evento se serializa y se guarda en `domain_event_log` con `processed=false`
2. **Procesamiento Periódico**: Un scheduler ejecuta `processPendingEvents()` cada X milisegundos
3. **Publicación**: Cada evento se deserializa, se crea un `EventEnvelope` y se publica a RabbitMQ
4. **Marcado como Procesado**: Si tiene éxito, se marca `processed=true` y `processed_at=now()`
5. **Manejo de Errores**: Si falla, se incrementa `retry_count` y se guarda el error
6. **Eventos Fallidos**: Si `retry_count >= max_retry_attempts`, se marca como procesado (fallido)
7. **Limpieza**: Diariamente se eliminan eventos procesados con más de X días

## Reintentos y Recuperación

El sistema usa Spring Retry con configuración exponencial:

```java
@Retryable(
    value = {Exception.class},
    maxAttemptsExpression = "${outbox.max-retry-attempts:3}",
    backoff = @Backoff(delayExpression = "${outbox.retry-delay:1000}")
)
```

Si todos los reintentos fallan, el método `@Recover` captura el evento y lo marca como fallido permanentemente.

## Monitoreo

### Health Check

```bash
curl http://localhost:8080/actuator/health/outbox
```

Respuesta:
```json
{
  "status": "UP",
  "details": {
    "enabled": true,
    "pendingEvents": 5,
    "failedEvents": 0,
    "batchSize": 50,
    "maxRetryAttempts": 3,
    "retentionDays": 30
  }
}
```

### Métricas

El sistema expone las siguientes métricas en Micrometer:

- `outbox.events.published`: Contador de eventos publicados exitosamente
- `outbox.events.failed`: Contador de eventos fallidos
- `outbox.events.retry`: Contador de reintentos

## Testing

### Test Unitario

```java
@Test
void shouldSaveEventForPublishing() {
    // Given
    MyEvent event = new MyEvent("test");
    
    // When
    String eventId = outboxService.saveForPublishing("test.event", event);
    
    // Then
    assertThat(eventId).isNotNull();
    verify(eventLogRepository).save(any(DomainEventLog.class));
}
```

### Test de Integración

```java
@SpringBootTest
@Transactional
class OutboxIntegrationTest {
    
    @Autowired
    private OutboxService outboxService;
    
    @Autowired
    private DomainEventLogRepository repository;
    
    @Test
    void shouldProcessPendingEvents() {
        // Given: evento guardado
        outboxService.saveForPublishing("test.event", new MyEvent("test"));
        
        // When: procesar eventos
        int processed = outboxService.processPendingEvents();
        
        // Then: evento marcado como procesado
        assertThat(processed).isEqualTo(1);
        List<DomainEventLog> events = repository.findAll();
        assertThat(events.get(0).isProcessed()).isTrue();
    }
}
```

## Troubleshooting

### Eventos No Se Procesan

1. Verificar que `app.outbox.enabled=true`
2. Verificar logs de `OutboxServiceImpl`
3. Verificar conectividad con RabbitMQ
4. Revisar tabla `domain_event_log` en BD

### Eventos Fallidos Acumulados

```sql
-- Ver eventos fallidos
SELECT event_id, event_type, retry_count, error_message, occurred_at
FROM domain_event_log
WHERE processed = false
AND retry_count >= 3
ORDER BY occurred_at DESC;
```

Acciones:
1. Analizar el `error_message` para identificar causa raíz
2. Corregir el problema (ej: esquema de evento, conectividad)
3. Opcionalmente, resetear `retry_count` para reintentar:

```sql
UPDATE domain_event_log
SET retry_count = 0, error_message = NULL
WHERE event_id = 'xxx';
```

### Alta Cantidad de Eventos Pendientes

1. Aumentar `batch-size`
2. Reducir `processing-rate` (más frecuente)
3. Verificar performance de RabbitMQ
4. Considerar escalar horizontalmente

## Mejores Prácticas

1. **Nombrar Eventos**: Usar formato `dominio.accion` (ej: `attendance.recorded`)
2. **Payloads Inmutables**: Los eventos no deben modificarse después de crearse
3. **Versionado**: Incluir versión de esquema para compatibilidad
4. **Idempotencia**: Los consumidores deben manejar mensajes duplicados
5. **Monitoreo**: Configurar alertas para eventos fallidos
6. **Testing**: Probar tanto el guardado como el procesamiento
7. **Limpieza**: Ajustar `retention-days` según volumen de eventos

## Referencias

- [Patrón Outbox - Microservices.io](https://microservices.io/patterns/data/transactional-outbox.html)
- [Spring Retry Documentation](https://docs.spring.io/spring-batch/docs/current/reference/html/retry.html)
- [RabbitMQ Best Practices](https://www.rabbitmq.com/best-practices.html)
