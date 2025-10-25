-- 1) Si aún existe la tabla antigua, la renombramos

DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.tables
    WHERE table_schema='public' AND table_name='inscripcion_alumno'
  ) THEN
    EXECUTE 'ALTER TABLE public.inscripcion_alumno RENAME TO inscripcion';
END IF;
END$$;

-- 2) Asegurar columna id como identity/serial si es necesario (opcional si ya estaba)
-- (si ya estaba con SERIAL no toques esto)

-- 3) Renombrar alumno_id -> inscripto_id (si existe)
DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='inscripcion' AND column_name='alumno_id'
  ) THEN
    EXECUTE 'ALTER TABLE public.inscripcion RENAME COLUMN alumno_id TO inscripto_id';
END IF;
END$$;

-- 4) Agregar columna rol_curso (con default transitorio para no romper NOT NULL)
ALTER TABLE public.inscripcion
    ADD COLUMN IF NOT EXISTS rol_curso VARCHAR(20);

-- Seteamos temporalmente un default para migrar datos existentes:
ALTER TABLE public.inscripcion
    ALTER COLUMN rol_curso SET DEFAULT 'ALUMNO';

UPDATE public.inscripcion
SET rol_curso = 'ALUMNO'
WHERE rol_curso IS NULL;

-- 5) Asegurar que nombre no sea nulo (si hubiera nulos, rellenamos desde usuarios)
-- Primero completamos desde usuarios (si hace falta)
UPDATE public.inscripcion i
SET nombre = u.nombre
    FROM public.usuarios u
WHERE i.inscripto_id = u.usuario_id
  AND (i.nombre IS NULL OR i.nombre = '');

-- Luego NOT NULLs
ALTER TABLE public.inscripcion
    ALTER COLUMN rol_curso SET NOT NULL;

ALTER TABLE public.inscripcion
    ALTER COLUMN nombre SET NOT NULL;

-- 6) Estado ya existía en tu modelo; asegurar NOT NULL si corresponde:
-- Ejemplo: si hay nulos los pasamos a 'ACTIVA' (ajustá a tu enum/valores)
UPDATE public.inscripcion
SET estado = 'ACTIVA'
WHERE estado IS NULL;

ALTER TABLE public.inscripcion
    ALTER COLUMN estado SET NOT NULL;

-- 7) Foreign keys a curso y usuarios (drop + create con nombres claros)
-- Borramos constraints con nombres viejos si existieran
DO $$
DECLARE
r RECORD;
BEGIN
FOR r IN
SELECT conname
FROM pg_constraint
WHERE conrelid = 'public.inscripcion'::regclass
      AND contype = 'f'
  LOOP
    EXECUTE format('ALTER TABLE public.inscripcion DROP CONSTRAINT %I', r.conname);
END LOOP;
END$$;

-- Creamos FKs nuevas
ALTER TABLE public.inscripcion
    ADD CONSTRAINT fk_inscripcion_curso
        FOREIGN KEY (curso_id) REFERENCES public.curso(curso_id)
            ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE public.inscripcion
    ADD CONSTRAINT fk_inscripcion_usuario
        FOREIGN KEY (inscripto_id) REFERENCES public.usuarios(usuario_id)
            ON UPDATE CASCADE ON DELETE CASCADE;

-- 8) Unique (curso_id, inscripto_id)
-- Borramos unique anteriores y creamos el nuevo
DO $$
DECLARE
r RECORD;
BEGIN
FOR r IN
SELECT conname
FROM pg_constraint
WHERE conrelid = 'public.inscripcion'::regclass
      AND contype = 'u'
  LOOP
    EXECUTE format('ALTER TABLE public.inscripcion DROP CONSTRAINT %I', r.conname);
END LOOP;
END$$;

ALTER TABLE public.inscripcion
    ADD CONSTRAINT uk_inscripcion_curso_inscripto UNIQUE (curso_id, inscripto_id);

-- 9) Índices útiles
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE c.relname = 'idx_inscripcion_curso' AND n.nspname='public'
  ) THEN
    EXECUTE 'CREATE INDEX idx_inscripcion_curso ON public.inscripcion(curso_id)';
END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE c.relname = 'idx_inscripcion_inscripto' AND n.nspname='public'
  ) THEN
    EXECUTE 'CREATE INDEX idx_inscripcion_inscripto ON public.inscripcion(inscripto_id)';
END IF;
END$$;

-- 10) (Opcional) limpiar default de rol_curso si no querés default permanente
ALTER TABLE public.inscripcion
    ALTER COLUMN rol_curso DROP DEFAULT;

-- 11) (Opcional) Renombrar secuencia si venía de inscripcion_alumno_id_seq
DO $$
DECLARE
seq_exists BOOLEAN;
BEGIN
SELECT EXISTS (
    SELECT 1 FROM pg_class WHERE relkind='S' AND relname='inscripcion_alumno_id_seq'
) INTO seq_exists;

IF seq_exists THEN
    EXECUTE 'ALTER SEQUENCE public.inscripcion_alumno_id_seq RENAME TO inscripcion_id_seq';
EXECUTE 'ALTER TABLE public.inscripcion ALTER COLUMN id SET DEFAULT nextval(''inscripcion_id_seq'')';
EXECUTE 'ALTER SEQUENCE public.inscripcion_id_seq OWNED BY public.inscripcion.id';
END IF;
END$$;
