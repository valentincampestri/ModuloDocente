-- V7__fix_rol_curso_default_y_regla_insert.sql
-- Asegura default y compat en la vista inscripcion_alumno para rol_curso

DO $$
BEGIN
  -- 1) Asegurar DEFAULT en la tabla inscripcion
  IF EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema='public' AND table_name='inscripcion' AND column_name='rol_curso'
  ) THEN
    -- Rellenar nulos existentes
    EXECUTE $q$UPDATE public.inscripcion SET rol_curso='ALUMNO' WHERE rol_curso IS NULL$q$;

    -- Setear DEFAULT (si ya estaba, no pasa nada)
    EXECUTE $q$ALTER TABLE public.inscripcion
                 ALTER COLUMN rol_curso SET DEFAULT 'ALUMNO'$q$;
  END IF;

  -- 2) Reemplazar la REGLA de INSERT de la vista de compatibilidad
  --    para enviar rol_curso='ALUMNO' explícitamente.
  IF EXISTS (
    SELECT 1 FROM pg_views
    WHERE schemaname='public' AND viewname='inscripcion_alumno'
  ) THEN
    -- Borrar la regla de insert si existe
    IF EXISTS (SELECT 1 FROM pg_rewrite WHERE rulename='insc_alumno_insert') THEN
      EXECUTE 'DROP RULE insc_alumno_insert ON public.inscripcion_alumno';
    END IF;

    -- Crear la nueva regla de INSERT con rol_curso='ALUMNO'
    EXECUTE $r$
      CREATE RULE insc_alumno_insert AS
      ON INSERT TO public.inscripcion_alumno
      DO INSTEAD
        INSERT INTO public.inscripcion (inscripto_id, curso_id, estado, nombre, rol_curso)
        VALUES (NEW.alumno_id, NEW.curso_id, NEW.estado, NEW.nombre, 'ALUMNO')
        RETURNING
          id,
          inscripto_id AS alumno_id,
          curso_id,
          estado,
          nombre;
    $r$;
  END IF;
END
$$;
