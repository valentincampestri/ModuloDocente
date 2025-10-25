# Portal Docente - Patrón Outbox

## 🎯 Descripción

Implementación del patrón Outbox siguiendo arquitectura hexagonal (ports & adapters) para garantizar consistencia entre operaciones de base de datos y publicación de eventos a RabbitMQ.

## 📐 Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                             │
│  • DomainEventLog (Entity)                                   │
│  • EventEnvelope (Value Object)                              │
│  • DomainEventPublisher (Port)                               │
└─────────────────────────────────────────────────────────────┘
                              ▲
                              │
┌─────────────────────────────┼───────────────────────────────┐
│                  APPLICATION LAYER                           │
│  • OutboxService (Port)                                      │
│  • OutboxServiceImpl (Implementation)                        │
│  • EventPublishingException                                  │
└─────────────────────────────┼───────────────────────────────┘
                              ▲
                              │
┌─────────────────────────────┼───────────────────────────────┐
│                 INFRASTRUCTURE LAYER                         │
│  • DomainEventLogRepository (JPA)                            │
│  • RabbitDomainEventPublisher (Adapter)                      │
│  • MockDomainEventPublisher (Test Adapter)                   │
│  • OutboxConfig, RabbitConfig                                │
│  • OutboxHealthIndicator                                     │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 Quick Start

### 1. Configuración

Crear/actualizar `application-outbox.yml`:

```yaml
app:
  outbox:
    enabled: true
    batch-size: 50
    processing-rate: 5000
    max-retry-attempts: 3
    retention-days: 30
    cleanup-enabled: true

portal:
  docente:
    events:
      enabled: true
```

### 2. Migración de Base de Datos

```bash
# Flyway ejecutará automáticamente:
# V14__update_domain_event_log.sql
```

### 3. Uso Básico

```java
@Service
@RequiredArgsConstructor
public class MyService {
    
    private final OutboxService outboxService;
    
    @Transactional
    public void doSomething() {
        // 1. Lógica de negocio
        MyEntity entity = repository.save(new MyEntity());
        
        // 2. Publicar evento (se guarda en la misma transacción)
        MyEvent event = new MyEvent(entity.getId(), entity.getName());
        String eventId = outboxService.saveForPublishing(
            "my.entity.created",
            event
        );
        
        log.info("Evento guardado: {}", eventId);
        // El evento se publicará automáticamente de forma asíncrona
    }
}
```

### 4. Uso Avanzado con Metadatos

```java
@Service
@RequiredArgsConstructor
public class MyService {
    
    private final OutboxService outboxService;
    
    @Transactional
    public void doSomethingAdvanced(String userId) {
        // Preparar metadatos
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("priority", "high");
        attributes.put("userId", userId);
        
        // Publicar con correlation ID y atributos
        String eventId = outboxService.saveForPublishing(
            "important.event",
            new MyEvent(),
            UUID.randomUUID().toString(), // correlationId
            attributes
        );
    }
}
```

## 📊 Monitoreo

### Health Check

```bash
curl http://localhost:8080/actuator/health/outbox
```

### Métricas

```bash
# Eventos publicados
curl http://localhost:8080/actuator/metrics/outbox.events.published

# Eventos fallidos
curl http://localhost:8080/actuator/metrics/outbox.events.failed

# Reintentos
curl http://localhost:8080/actuator/metrics/outbox.events.retry
```

### Consultas SQL de Monitoreo

```sql
-- Eventos pendientes
SELECT COUNT(*) FROM domain_event_log 
WHERE processed = false AND retry_count < 3;

-- Eventos fallidos
SELECT * FROM domain_event_log 
WHERE processed = false AND retry_count >= 3;

-- Últimos eventos
SELECT event_id, event_type, occurred_at, processed, retry_count 
FROM domain_event_log 
ORDER BY occurred_at DESC 
LIMIT 10;
```

## 🔧 Configuración Detallada

| Propiedad | Default | Descripción |
|-----------|---------|-------------|
| `app.outbox.enabled` | `true` | Habilita el procesamiento de eventos |
| `app.outbox.batch-size` | `50` | Eventos a procesar por ciclo |
| `app.outbox.processing-rate` | `5000` | Intervalo entre ejecuciones (ms) |
| `app.outbox.initial-delay` | `10000` | Espera antes del primer procesamiento (ms) |
| `app.outbox.max-retry-attempts` | `3` | Reintentos antes de marcar como fallido |
| `app.outbox.retry-delay` | `5000` | Tiempo entre reintentos (ms) |
| `app.outbox.retention-days` | `30` | Días para conservar eventos procesados |
| `app.outbox.cleanup-time` | `"01:00"` | Hora de limpieza (HH:mm) |
| `app.outbox.cleanup-enabled` | `true` | Habilita limpieza automática |

## 🧪 Testing

### Test Unitario

```java
@ExtendWith(MockitoExtension.class)
class MyServiceTest {
    
    @Mock
    private OutboxService outboxService;
    
    @InjectMocks
    private MyService myService;
    
    @Test
    void shouldPublishEvent() {
        // Given
        when(outboxService.saveForPublishing(anyString(), any()))
            .thenReturn("event-id-123");
        
        // When
        myService.doSomething();
        
        // Then
        verify(outboxService).saveForPublishing(
            eq("my.entity.created"),
            any(MyEvent.class)
        );
    }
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
    void shouldStoreEventInDatabase() {
        // When
        String eventId = outboxService.saveForPublishing(
            "test.event",
            new MyEvent("test")
        );
        
        // Then
        Optional<DomainEventLog> event = repository
            .findAll()
            .stream()
            .filter(e -> e.getEventId().equals(eventId))
            .findFirst();
            
        assertThat(event).isPresent();
        assertThat(event.get().getEventType()).isEqualTo("test.event");
        assertThat(event.get().isProcessed()).isFalse();
    }
}
```

## 🐛 Troubleshooting

### Problema: Eventos no se procesan

**Diagnóstico:**
```bash
# 1. Verificar configuración
curl http://localhost:8080/actuator/health/outbox

# 2. Revisar logs
grep "OutboxServiceImpl" logs/application.log

# 3. Verificar BD
SELECT * FROM domain_event_log WHERE processed = false LIMIT 10;
```

**Soluciones:**
1. Verificar que `app.outbox.enabled=true`
2. Verificar conectividad con RabbitMQ
3. Revisar logs de errores en `error_message`

### Problema: Eventos fallidos acumulados

**Diagnóstico:**
```sql
SELECT event_type, COUNT(*), MAX(error_message)
FROM domain_event_log
WHERE processed = false AND retry_count >= 3
GROUP BY event_type;
```

**Soluciones:**
1. Analizar `error_message` para identificar causa
2. Corregir problema (esquema, conectividad, etc.)
3. Resetear eventos si es necesario:
```sql
UPDATE domain_event_log
SET retry_count = 0, error_message = NULL
WHERE event_id IN ('event-id-1', 'event-id-2');
```

### Problema: Alto consumo de disco

**Diagnóstico:**
```sql
SELECT 
    DATE_TRUNC('day', occurred_at) as day,
    COUNT(*) as events,
    pg_size_pretty(SUM(length(payload))) as size
FROM domain_event_log
GROUP BY day
ORDER BY day DESC;
```

**Soluciones:**
1. Reducir `retention-days`
2. Ejecutar limpieza manual:
```sql
DELETE FROM domain_event_log
WHERE processed = true 
AND processed_at < NOW() - INTERVAL '7 days';
```

## 📚 Documentación Adicional

- **[Guía Completa del Patrón Outbox](docs/outbox-pattern.md)**: Arquitectura, uso, y mejores prácticas
- **[Resumen de Implementación](docs/outbox-implementation-summary.md)**: Cambios técnicos y estructura
- **[API Reference](https://javadoc.io)**: Documentación de las clases

## 🎨 Mejores Prácticas

### 1. Nombrar Eventos

```java
// ✅ Correcto
"attendance.recorded"
"grade.published"
"course.completed"

// ❌ Incorrecto
"AttendanceRecorded"
"gradePublished"
"course_completed"
```

### 2. Diseño de Eventos

```java
// ✅ Correcto: Inmutable, con toda la información necesaria
@Value
public class AttendanceRecordedEvent {
    Long studentId;
    Long courseId;
    LocalDate date;
    AttendanceStatus status;
    OffsetDateTime recordedAt;
}

// ❌ Incorrecto: Mutable, solo IDs
public class AttendanceEvent {
    private Long id; // Solo ID, requiere consulta adicional
    public void setId(Long id) { this.id = id; }
}
```

### 3. Manejo en Consumidores

```java
// ✅ Consumidor idempotente
@RabbitListener(queues = "attendance.queue")
public void handleAttendance(AttendanceRecordedEvent event) {
    // 1. Verificar si ya se procesó (idempotencia)
    if (processedEventRepository.exists(event.getEventId())) {
        log.debug("Evento ya procesado: {}", event.getEventId());
        return;
    }
    
    // 2. Procesar
    attendanceProcessor.process(event);
    
    // 3. Marcar como procesado
    processedEventRepository.save(event.getEventId());
}
```

### 4. Testing con Outbox Deshabilitado

```yaml
# application-test.yml
app:
  outbox:
    enabled: false  # No procesar automáticamente en tests
```

```java
@SpringBootTest
@ActiveProfiles("test")
class MyServiceTest {
    
    @Test
    void shouldStoreEventButNotProcess() {
        // Given
        myService.doSomething();
        
        // Then: evento guardado pero no procesado
        DomainEventLog event = repository.findByEventType("my.event").get(0);
        assertThat(event.isProcessed()).isFalse();
    }
}
```

## 🔄 Migración desde Versión Anterior

Si ya tenías `OutboxEventPublisher`, el código sigue funcionando:

```java
// Código legacy (sigue funcionando)
@Autowired
private OutboxEventPublisher publisher;

publisher.saveForPublishing("event.type", payload);
```

**Pero recomendamos migrar a:**

```java
// Nuevo código
@Autowired
private OutboxService outboxService;

outboxService.saveForPublishing("event.type", payload);
```

**Ventajas:**
- Interfaz más limpia y clara
- Mejor testabilidad
- Sigue principios SOLID
- Preparado para futuras extensiones

## 📝 Changelog

### v2.0.0 (2025-10-20)
- ✅ Refactorización a arquitectura hexagonal
- ✅ Creación de `OutboxService` interface
- ✅ Implementación de `OutboxServiceImpl`
- ✅ Health indicator para monitoreo
- ✅ Migración de BD con nuevos campos
- ✅ Tests unitarios
- ✅ Documentación completa
- ⚠️ `OutboxEventPublisher` marcado como deprecated

### v1.0.0 (2025-XX-XX)
- Implementación inicial del patrón Outbox

## 👥 Contribuir

Para contribuir:
1. Leer [guía completa](docs/outbox-pattern.md)
2. Crear feature branch
3. Incluir tests
4. Actualizar documentación
5. Crear PR

## 📞 Soporte

- **Documentación**: `docs/outbox-pattern.md`
- **Health Check**: `/actuator/health/outbox`
- **Métricas**: `/actuator/metrics/outbox.*`
- **Logs**: Buscar por `OutboxServiceImpl`

---

**Implementado con ❤️ siguiendo principios SOLID y arquitectura hexagonal**
