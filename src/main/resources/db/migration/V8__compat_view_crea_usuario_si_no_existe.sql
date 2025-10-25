-- V8__compat_view_crea_usuario_si_no_existe.sql
-- Hace que un INSERT en la vista public.inscripcion_alumno cree (si falta) el usuario en public.usuarios
-- y luego inserte en public.inscripcion. Idempotente.

DO $$
BEGIN
  -- Asegurar que la vista exista
  IF NOT EXISTS (SELECT 1 FROM pg_views WHERE schemaname='public' AND viewname='inscripcion_alumno') THEN
    RAISE NOTICE 'Vista public.inscripcion_alumno no existe; no se crea trigger.';
    RETURN;
  END IF;

  -- Si existía una RULE anterior, la removemos (la V7 ya podría haberla creado)
  IF EXISTS (SELECT 1 FROM pg_rewrite WHERE rulename='insc_alumno_insert') THEN
    EXECUTE 'DROP RULE insc_alumno_insert ON public.inscripcion_alumno';
  END IF;

  -- Creamos/replace la función del trigger
  EXECUTE $fn$
  CREATE OR REPLACE FUNCTION public.fn_insc_alumno_insert() RETURNS trigger
  LANGUAGE plpgsql AS
  $BODY$
  DECLARE
    has_nombre   boolean;
    has_rol      boolean;
    has_email    boolean;
    has_password boolean;
  BEGIN
    -- Detectamos columnas presentes en public.usuarios
    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='nombre'
    ) INTO has_nombre;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='rol'
    ) INTO has_rol;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='email'
    ) INTO has_email;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='password'
    ) INTO has_password;

    -- 1) Asegurar que exista el usuario (UPSERT por PK id)
    IF has_nombre OR has_rol OR has_email OR has_password THEN
      INSERT INTO public.usuarios (
        id
        , nombre
        , rol
        , email
        , password
      )
      VALUES (
        NEW.alumno_id
        , CASE WHEN has_nombre THEN NEW.nombre ELSE NULL END
        , CASE WHEN has_rol THEN 'ALUMNO' ELSE NULL END
        , CASE WHEN has_email THEN ('alumno' || NEW.alumno_id || '@example.com') ELSE NULL END
        , CASE WHEN has_password THEN 'changeme' ELSE NULL END
      )
      ON CONFLICT (id) DO NOTHING;
    ELSE
      -- Solo columna id (o no necesitamos otras): insertar por si no existe
      INSERT INTO public.usuarios (id)
      VALUES (NEW.alumno_id)
      ON CONFLICT (id) DO NOTHING;
    END IF;

    -- 2) Insertar en inscripcion con rol_curso='ALUMNO'
    INSERT INTO public.inscripcion (inscripto_id, curso_id, estado, nombre, rol_curso)
    VALUES (NEW.alumno_id, NEW.curso_id, NEW.estado, NEW.nombre, 'ALUMNO')
    RETURNING id INTO NEW.id;

    -- Devolvemos la fila "vista" con alias esperados por la view
    RETURN NEW;
  END
  $BODY$;
  $fn$;

  -- Si ya hay un trigger con ese nombre, lo reemplazamos
  IF EXISTS (
    SELECT 1 FROM pg_trigger
    WHERE tgname='trg_insc_alumno_insert'
  ) THEN
    EXECUTE 'DROP TRIGGER trg_insc_alumno_insert ON public.inscripcion_alumno';
  END IF;

  -- Crear el INSTEAD OF INSERT trigger sobre la vista
  EXECUTE $tg$
    CREATE TRIGGER trg_insc_alumno_insert
    INSTEAD OF INSERT ON public.inscripcion_alumno
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_insc_alumno_insert();
  $tg$;
END
$$;
