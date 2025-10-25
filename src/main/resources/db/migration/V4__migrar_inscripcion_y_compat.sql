-- V4__migrar_inscripcion_y_compat.sql
-- Arregla FKs en 'inscripcion' y 'asignacion_docente' y redirige FKs
-- de 'public.usuario' -> 'public.usuarios' si y solo si 'public.usuario' existe.
-- Idempotente.

-----------------------------
-- 0) Renombrar alumno_id -> inscripto_id (si aplica)
-----------------------------
DO $do$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='inscripcion' AND column_name='alumno_id'
  )
  AND NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='inscripcion' AND column_name='inscripto_id'
  ) THEN
    EXECUTE 'ALTER TABLE public.inscripcion RENAME COLUMN alumno_id TO inscripto_id';
  END IF;
END
$do$;

-----------------------------
-- 1) Detectar PKs y normalizar INSCRIPCION + ASIGNACION_DOCENTE
-----------------------------
DO $do$
DECLARE
  usuarios_pk text := NULL;
  curso_pk    text := NULL;
  r RECORD;
BEGIN
  -- PK de public.usuarios
  IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema='public' AND table_name='usuarios') THEN
    SELECT a.attname INTO usuarios_pk
    FROM pg_index i
    JOIN pg_class c ON c.oid = i.indrelid
    JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY (i.indkey)
    WHERE i.indisprimary
      AND c.relname = 'usuarios'
      AND c.relnamespace = 'public'::regnamespace
    LIMIT 1;
  END IF;

  -- PK de public.curso
  IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema='public' AND table_name='curso') THEN
    SELECT a.attname INTO curso_pk
    FROM pg_index i
    JOIN pg_class c ON c.oid = i.indrelid
    JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY (i.indkey)
    WHERE i.indisprimary
      AND c.relname = 'curso'
      AND c.relnamespace = 'public'::regnamespace
    LIMIT 1;
  END IF;

  IF usuarios_pk IS NULL THEN
    RAISE NOTICE 'No se pudo detectar PK de public.usuarios; se omiten FKs hacia usuarios.';
  END IF;
  IF curso_pk IS NULL THEN
    RAISE NOTICE 'No se pudo detectar PK de public.curso; se omiten FKs hacia curso.';
  END IF;

  -----------------------------
  -- 2) FKs/UK/Índices en INSCRIPCION
  -----------------------------
  IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema='public' AND table_name='inscripcion') THEN
    -- Drop FKs existentes
    FOR r IN
      SELECT conname
      FROM pg_constraint
      WHERE conrelid = 'public.inscripcion'::regclass AND contype = 'f'
    LOOP
      EXECUTE format('ALTER TABLE public.inscripcion DROP CONSTRAINT %I', r.conname);
    END LOOP;

    -- FK inscripto_id -> usuarios(PK)
    IF usuarios_pk IS NOT NULL
       AND EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='inscripto_id')
       AND NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid='public.inscripcion'::regclass AND conname='fk_inscripcion_usuario')
    THEN
      EXECUTE format(
        'ALTER TABLE public.inscripcion
           ADD CONSTRAINT fk_inscripcion_usuario
           FOREIGN KEY (inscripto_id) REFERENCES public.usuarios(%I)
           ON UPDATE CASCADE ON DELETE CASCADE',
        usuarios_pk
      );
    END IF;

    -- FK curso_id -> curso(PK)
    IF curso_pk IS NOT NULL
       AND EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='curso_id')
       AND NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid='public.inscripcion'::regclass AND conname='fk_inscripcion_curso')
    THEN
      EXECUTE format(
        'ALTER TABLE public.inscripcion
           ADD CONSTRAINT fk_inscripcion_curso
           FOREIGN KEY (curso_id) REFERENCES public.curso(%I)
           ON UPDATE CASCADE ON DELETE CASCADE',
        curso_pk
      );
    END IF;

    -- Unique (curso_id, inscripto_id)
    FOR r IN
      SELECT conname
      FROM pg_constraint
      WHERE conrelid = 'public.inscripcion'::regclass AND contype = 'u'
    LOOP
      EXECUTE format('ALTER TABLE public.inscripcion DROP CONSTRAINT %I', r.conname);
    END LOOP;

    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='curso_id')
       AND EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='inscripto_id')
       AND NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid='public.inscripcion'::regclass AND conname='uk_inscripcion_curso_inscripto')
    THEN
      EXECUTE 'ALTER TABLE public.inscripcion
                 ADD CONSTRAINT uk_inscripcion_curso_inscripto
                 UNIQUE (curso_id, inscripto_id)';
    END IF;

    -- Índices
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='curso_id')
       AND NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                       WHERE c.relname='idx_inscripcion_curso' AND n.nspname='public') THEN
      EXECUTE 'CREATE INDEX idx_inscripcion_curso ON public.inscripcion(curso_id)';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='inscripcion' AND column_name='inscripto_id')
       AND NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                       WHERE c.relname='idx_inscripcion_inscripto' AND n.nspname='public') THEN
      EXECUTE 'CREATE INDEX idx_inscripcion_inscripto ON public.inscripcion(inscripto_id)';
    END IF;
  END IF;

  -----------------------------
  -- 3) FKs en ASIGNACION_DOCENTE (docente_id -> usuarios, curso_id -> curso)
  -----------------------------
  IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema='public' AND table_name='asignacion_docente') THEN
    -- Drop FKs existentes
    FOR r IN
      SELECT conname
      FROM pg_constraint
      WHERE conrelid = 'public.asignacion_docente'::regclass AND contype = 'f'
    LOOP
      EXECUTE format('ALTER TABLE public.asignacion_docente DROP CONSTRAINT %I', r.conname);
    END LOOP;

    -- docente_id -> usuarios(PK)
    IF usuarios_pk IS NOT NULL
       AND EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='asignacion_docente' AND column_name='docente_id')
       AND NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid='public.asignacion_docente'::regclass AND conname='fk_asig_docente')
    THEN
      EXECUTE format(
        'ALTER TABLE public.asignacion_docente
           ADD CONSTRAINT fk_asig_docente
           FOREIGN KEY (docente_id) REFERENCES public.usuarios(%I)
           ON UPDATE CASCADE ON DELETE CASCADE',
        usuarios_pk
      );
    END IF;

    -- curso_id -> curso(PK)
    IF curso_pk IS NOT NULL
       AND EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='asignacion_docente' AND column_name='curso_id')
       AND NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid='public.asignacion_docente'::regclass AND conname='fk_asig_curso')
    THEN
      EXECUTE format(
        'ALTER TABLE public.asignacion_docente
           ADD CONSTRAINT fk_asig_curso
           FOREIGN KEY (curso_id) REFERENCES public.curso(%I)
           ON UPDATE CASCADE ON DELETE CASCADE',
        curso_pk
      );
    END IF;
  END IF;
END
$do$;

-----------------------------
-- 4a) Secuencia heredada de inscripcion_alumno (si existía)
-----------------------------
DO $do$
BEGIN
  IF EXISTS (
    SELECT 1
    FROM pg_class c
    JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE c.relkind = 'S'
      AND n.nspname = 'public'
      AND c.relname = 'inscripcion_alumno_id_seq'
  ) THEN
    EXECUTE 'ALTER SEQUENCE public.inscripcion_alumno_id_seq RENAME TO inscripcion_id_seq';
    EXECUTE 'ALTER TABLE public.inscripcion ALTER COLUMN id SET DEFAULT nextval(''inscripcion_id_seq''::regclass)';
    EXECUTE 'ALTER SEQUENCE public.inscripcion_id_seq OWNED BY public.inscripcion.id';
  END IF;
END
$do$;

-----------------------------
-- 4b) Redirigir FKs desde public.usuario -> public.usuarios (solo si public.usuario existe)
-----------------------------
DO $do$
DECLARE
  r RECORD;
  col_list text;
  usuarios_pk text;
  usuario_rel regclass := to_regclass('public.usuario');
BEGIN
  -- si no existe public.usuario, no hay nada que redirigir
  IF usuario_rel IS NULL THEN
    RAISE NOTICE 'public.usuario no existe; se omite la redirección de FKs.';
    RETURN;
  END IF;

  -- detectar PK de public.usuarios
  SELECT a.attname INTO usuarios_pk
  FROM pg_index i
  JOIN pg_class c ON c.oid = i.indrelid
  JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY (i.indkey)
  WHERE i.indisprimary
    AND c.relname = 'usuarios'
    AND c.relnamespace = 'public'::regnamespace
  LIMIT 1;

  IF usuarios_pk IS NULL THEN
    RAISE NOTICE 'No se pudo detectar PK de public.usuarios; no se redirigen FKs desde public.usuario.';
    RETURN;
  END IF;

  -- recorrer todas las FKs que referencian a public.usuario
  FOR r IN
    SELECT conname, conrelid
    FROM pg_constraint
    WHERE confrelid = usuario_rel
      AND contype = 'f'
  LOOP
    -- obtener lista de columnas origen de esa FK (en la tabla r.conrelid)
    SELECT string_agg(quote_ident(a.attname), ',' ORDER BY k.ord)
      INTO col_list
    FROM pg_constraint c
    JOIN LATERAL unnest(c.conkey) WITH ORDINALITY AS k(attnum, ord) ON TRUE
    JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = k.attnum
    WHERE c.conname = r.conname
      AND c.conrelid = r.conrelid;

    -- dropear la FK vieja (a public.usuario)
    EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', r.conrelid::regclass, r.conname);

    -- recrearla apuntando a public.usuarios(usuarios_pk) con las mismas columnas origen
    EXECUTE format(
      'ALTER TABLE %s
         ADD CONSTRAINT %I FOREIGN KEY (%s)
         REFERENCES public.usuarios(%I)
         ON UPDATE CASCADE ON DELETE CASCADE',
      r.conrelid::regclass, r.conname, col_list, usuarios_pk
    );
  END LOOP;
END
$do$;

-- (Opcional, solo cuando estés seguro de que nadie la usa)
-- DROP TABLE IF EXISTS public.usuario CASCADE;
