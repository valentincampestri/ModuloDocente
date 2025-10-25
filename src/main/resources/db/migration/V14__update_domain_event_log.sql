-- Actualización de la tabla domain_event_log para soportar el patrón Outbox completo

-- Agregar columnas para seguimiento de procesamiento
ALTER TABLE domain_event_log
ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(100),
ADD COLUMN IF NOT EXISTS processed BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN IF NOT EXISTS processed_at TIMESTAMP WITH TIME ZONE,
ADD COLUMN IF NOT EXISTS retry_count INTEGER NOT NULL DEFAULT 0,
ADD COLUMN IF NOT EXISTS error_message VARCHAR(4000),
ADD COLUMN IF NOT EXISTS last_attempt_at TIMESTAMP WITH TIME ZONE;

-- Modificar la columna producer para que sea nullable (se establece al guardar)
ALTER TABLE domain_event_log
ALTER COLUMN producer DROP NOT NULL;

-- Agregar índice único para event_id
CREATE UNIQUE INDEX IF NOT EXISTS uk_domain_event_log_event_id ON domain_event_log(event_id);

-- Agregar índices para mejorar el rendimiento en consultas comunes
CREATE INDEX IF NOT EXISTS idx_processed ON domain_event_log(processed);
CREATE INDEX IF NOT EXISTS idx_processed_at ON domain_event_log(processed_at);
CREATE INDEX IF NOT EXISTS idx_retry_count ON domain_event_log(retry_count);
CREATE INDEX IF NOT EXISTS idx_correlation_id ON domain_event_log(correlation_id);

-- Comentarios para documentación
COMMENT ON COLUMN domain_event_log.correlation_id IS 'ID de correlación para seguimiento entre servicios';
COMMENT ON COLUMN domain_event_log.processed IS 'Indica si el evento fue procesado exitosamente';
COMMENT ON COLUMN domain_event_log.processed_at IS 'Fecha y hora en que se procesó el evento';
COMMENT ON COLUMN domain_event_log.retry_count IS 'Número de intentos de procesamiento';
COMMENT ON COLUMN domain_event_log.error_message IS 'Detalles del último error de procesamiento';
COMMENT ON COLUMN domain_event_log.last_attempt_at IS 'Fecha y hora del último intento de procesamiento';
