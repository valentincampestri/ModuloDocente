-- V6__compat_inscripcion_alumno_view.sql
-- Compatibilidad para código que aún usa la tabla vieja 'inscripcion_alumno'
-- Crea una vista actualizable y reglas para INSERT/UPDATE/DELETE con RETURNING.

DO $$
BEGIN
  -- Si ya existe una tabla real con ese nombre, no hacemos nada.
  IF EXISTS (
    SELECT 1 FROM information_schema.tables
    WHERE table_schema='public' AND table_name='inscripcion_alumno'
  ) THEN
    RAISE NOTICE 'Ya existe tabla public.inscripcion_alumno; no se crea la vista de compat.';
    RETURN;
  END IF;

  -- Si ya existe la vista, no la recreamos.
  IF NOT EXISTS (
    SELECT 1
    FROM pg_views
    WHERE schemaname='public' AND viewname='inscripcion_alumno'
  ) THEN
    EXECUTE $v$
      CREATE VIEW public.inscripcion_alumno AS
      SELECT
        i.id,
        i.inscripto_id AS alumno_id,
        i.curso_id,
        i.estado,
        i.nombre
      FROM public.inscripcion i
    $v$;
  END IF;

  -- Reglas para que la vista sea 100% actualizable y soporte RETURNING
  -- (aunque PostgreSQL puede volverla auto-actualizable, con reglas
  -- garantizamos compat total y el RETURNING del Seeder).

  -- DROP de reglas previas si existieran (idempotente)
  IF EXISTS (SELECT 1 FROM pg_rewrite WHERE rulename='insc_alumno_insert') THEN
    EXECUTE 'DROP RULE insc_alumno_insert ON public.inscripcion_alumno';
  END IF;
  IF EXISTS (SELECT 1 FROM pg_rewrite WHERE rulename='insc_alumno_update') THEN
    EXECUTE 'DROP RULE insc_alumno_update ON public.inscripcion_alumno';
  END IF;
  IF EXISTS (SELECT 1 FROM pg_rewrite WHERE rulename='insc_alumno_delete') THEN
    EXECUTE 'DROP RULE insc_alumno_delete ON public.inscripcion_alumno';
  END IF;

  -- INSERT
  EXECUTE $r$
    CREATE RULE insc_alumno_insert AS
    ON INSERT TO public.inscripcion_alumno
    DO INSTEAD
      INSERT INTO public.inscripcion (inscripto_id, curso_id, estado, nombre)
      VALUES (NEW.alumno_id, NEW.curso_id, NEW.estado, NEW.nombre)
      RETURNING
        id,
        inscripto_id AS alumno_id,
        curso_id,
        estado,
        nombre;
  $r$;

  -- UPDATE
  EXECUTE $r$
    CREATE RULE insc_alumno_update AS
    ON UPDATE TO public.inscripcion_alumno
    DO INSTEAD
      UPDATE public.inscripcion
         SET inscripto_id = NEW.alumno_id,
             curso_id    = NEW.curso_id,
             estado      = NEW.estado,
             nombre      = NEW.nombre
       WHERE id = OLD.id
      RETURNING
        id,
        inscripto_id AS alumno_id,
        curso_id,
        estado,
        nombre;
  $r$;

  -- DELETE
  EXECUTE $r$
    CREATE RULE insc_alumno_delete AS
    ON DELETE TO public.inscripcion_alumno
    DO INSTEAD
      DELETE FROM public.inscripcion
       WHERE id = OLD.id
      RETURNING
        id,
        inscripto_id AS alumno_id,
        curso_id,
        estado,
        nombre;
  $r$;

  RAISE NOTICE 'Vista de compat public.inscripcion_alumno creada/actualizada.';
END
$$;