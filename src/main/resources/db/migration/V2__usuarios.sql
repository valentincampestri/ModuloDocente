-- V2__usuarios.sql
-- Crea la tabla usuarios (o renombra docentes -> usuarios si existiera)

-- a) Si existe 'docentes' y no 'usuarios', renombrá
DO $$
BEGIN
  IF to_regclass('public.usuarios') IS NULL
     AND to_regclass('public.docentes') IS NOT NULL THEN
    EXECUTE 'ALTER TABLE public.docentes RENAME TO usuarios';
END IF;
END$$;

-- b) Si NO existe 'usuarios', crearla desde cero (snake_case)
DO $$
BEGIN
  IF to_regclass('public.usuarios') IS NULL THEN
    EXECUTE $SQL$
CREATE TABLE public.usuarios (
                                 usuario_id  BIGINT       PRIMARY KEY,
                                 email       VARCHAR(255) NOT NULL UNIQUE,
                                 nombre      VARCHAR(255) NOT NULL,
                                 activo      BOOLEAN      NOT NULL DEFAULT TRUE,
                                 password    VARCHAR(255) NOT NULL,
                                 dni         INTEGER      NOT NULL,
                                 rol_usuario VARCHAR(100) NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON public.usuarios(email);
$SQL$;
END IF;
END$$;
