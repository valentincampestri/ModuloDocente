DO $$
BEGIN
  -- Si la vista no existe, no hacemos nada
  IF NOT EXISTS (
    SELECT 1 FROM pg_views
    WHERE schemaname = 'public' AND viewname = 'inscripcion_alumno'
  ) THEN
    RAISE NOTICE 'Vista public.inscripcion_alumno no existe; no se ajusta trigger.';
    RETURN;
  END IF;

  -- Dropear trigger previo si existe
  IF EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_insc_alumno_insert') THEN
    EXECUTE 'DROP TRIGGER trg_insc_alumno_insert ON public.inscripcion_alumno';
  END IF;

  -- Dropear función previa si existe
  IF EXISTS (SELECT 1 FROM pg_proc WHERE proname = 'fn_insc_alumno_insert') THEN
    EXECUTE 'DROP FUNCTION public.fn_insc_alumno_insert()';
  END IF;

  -- Crear función
  EXECUTE $fn$
  CREATE OR REPLACE FUNCTION public.fn_insc_alumno_insert() RETURNS trigger
  LANGUAGE plpgsql AS
  $BODY$
  DECLARE
    pk_col       text;     -- PK real de public.usuarios (ej: usuario_id)
    has_nombre   boolean;
    has_rol_usr  boolean;
    has_email    boolean;
    has_password boolean;
    has_activo   boolean;
    has_dni      boolean;

    sql_ins_usu  text;     -- INSERT dinámico a usuarios
    cols_extra   text := '';
    vals_extra   text := '';

    -- valor de dni de fallback (si la columna existe y es NOT NULL)
    v_dni text;
  BEGIN
    -- Detectar PK real de public.usuarios
    SELECT a.attname
      INTO pk_col
    FROM pg_index i
    JOIN pg_class c ON c.oid = i.indrelid
    JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY (i.indkey)
    WHERE i.indisprimary AND c.relname = 'usuarios'
    LIMIT 1;

    IF pk_col IS NULL THEN
      RAISE EXCEPTION 'No se pudo detectar la PK de public.usuarios';
    END IF;

    -- Qué columnas existen en usuarios
    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='nombre'
    ) INTO has_nombre;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='rol_usuario'
    ) INTO has_rol_usr;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='email'
    ) INTO has_email;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='password'
    ) INTO has_password;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='activo'
    ) INTO has_activo;

    SELECT EXISTS (
      SELECT 1 FROM information_schema.columns
      WHERE table_schema='public' AND table_name='usuarios' AND column_name='dni'
    ) INTO has_dni;

    -- Armar INSERT a usuarios: PK primero con el alumno_id
    sql_ins_usu := format('INSERT INTO public.usuarios (%I', pk_col);
    vals_extra  := format('%L', NEW.alumno_id); -- literal seguro

    IF has_nombre THEN
      cols_extra := cols_extra || ', nombre';
      vals_extra := vals_extra || ', ' || format('%L', NEW.nombre);
    END IF;

    IF has_rol_usr THEN
      cols_extra := cols_extra || ', rol_usuario';
      vals_extra := vals_extra || ', ' || format('%L', 'ALUMNO');
    END IF;

    IF has_email THEN
      cols_extra := cols_extra || ', email';
      vals_extra := vals_extra || ', ' || format('%L', 'alumno' || NEW.alumno_id || '@example.com');
    END IF;

    IF has_password THEN
      cols_extra := cols_extra || ', password';
      vals_extra := vals_extra || ', ' || format('%L', 'changeme');
    END IF;

    IF has_activo THEN
      cols_extra := cols_extra || ', activo';
      vals_extra := vals_extra || ', ' || format('%L', true);
    END IF;

    IF has_dni THEN
      -- Generar un DNI de fallback (8 dígitos) a partir del alumno_id
      v_dni := lpad(NEW.alumno_id::text, 8, '0');
      cols_extra := cols_extra || ', dni';
      vals_extra := vals_extra || ', ' || format('%L', v_dni);
    END IF;

    sql_ins_usu := sql_ins_usu || cols_extra || ') VALUES (' || vals_extra || ') ' ||
                   format('ON CONFLICT (%I) DO NOTHING', pk_col);

    -- Ejecutar el INSERT a usuarios
    EXECUTE sql_ins_usu;

    -- Insertar en inscripcion con rol_curso='ALUMNO'
    INSERT INTO public.inscripcion (inscripto_id, curso_id, estado, nombre, rol_curso)
    VALUES (NEW.alumno_id, NEW.curso_id, NEW.estado, NEW.nombre, 'ALUMNO')
    RETURNING id INTO NEW.id;

    RETURN NEW;
  END
  $BODY$;
  $fn$;

  -- Crear el trigger INSTEAD OF INSERT sobre la vista
  EXECUTE $tg$
    CREATE TRIGGER trg_insc_alumno_insert
    INSTEAD OF INSERT ON public.inscripcion_alumno
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_insc_alumno_insert();
  $tg$;
END
$$;
