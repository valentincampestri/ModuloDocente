CREATE TABLE usuario (
    docente_id BIGINT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE curso (
    curso_id BIGINT PRIMARY KEY,
    materia_id BIGINT NOT NULL,
    materia VARCHAR(255) NOT NULL,
    comision VARCHAR(50) NOT NULL,
    modalidad VARCHAR(20) NOT NULL,
    campus VARCHAR(100) NOT NULL,
    aula VARCHAR(100),
    periodo VARCHAR(50) NOT NULL,
    dia_semana VARCHAR(20) NOT NULL,
    turno VARCHAR(20) NOT NULL,
    promocionable BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE asignacion_docente (
    id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    docente_id BIGINT NOT NULL,
    rol VARCHAR(20) NOT NULL,
    CONSTRAINT uk_asig_curso_docente UNIQUE (curso_id, docente_id),
    CONSTRAINT fk_asig_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id),
    CONSTRAINT fk_asig_docente FOREIGN KEY (docente_id) REFERENCES usuario(docente_id)
);

CREATE TABLE inscripcion_alumno (
    id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT fk_inscripcion_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id)
);

CREATE TABLE registro_asistencia (
    id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    creado_por BIGINT NOT NULL,
    creado_en TIMESTAMP NOT NULL,
    actualizado_por BIGINT,
    actualizado_en TIMESTAMP,
    CONSTRAINT uk_regasist_curso_fecha UNIQUE (curso_id, fecha),
    CONSTRAINT fk_regasist_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id)
);

CREATE TABLE item_asistencia (
    id BIGSERIAL PRIMARY KEY,
    registro_asistencia_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    actualizado_por BIGINT NOT NULL,
    actualizado_en TIMESTAMP NOT NULL,
    CONSTRAINT fk_itemasist_registro FOREIGN KEY (registro_asistencia_id) REFERENCES registro_asistencia(id),
    CONSTRAINT uk_itemasist_registro_alumno UNIQUE (registro_asistencia_id, alumno_id)
);

CREATE INDEX idx_itemasist_registro ON item_asistencia(registro_asistencia_id);

CREATE TABLE evaluacion (
    assessment_id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT fk_evaluacion_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id)
);

CREATE INDEX idx_eval_curso ON evaluacion(curso_id);
CREATE INDEX idx_eval_curso_fecha ON evaluacion(curso_id, fecha);

CREATE TABLE calificacion (
    id BIGSERIAL PRIMARY KEY,
    alumno_id BIGINT NOT NULL,
    assessment_id BIGINT NOT NULL,
    valor VARCHAR(10),
    publicado BOOLEAN NOT NULL DEFAULT FALSE,
    publicado_por BIGINT,
    publicado_en TIMESTAMP,
    CONSTRAINT uk_calif_alumno_assessment UNIQUE (alumno_id, assessment_id),
    CONSTRAINT fk_calif_assessment FOREIGN KEY (assessment_id) REFERENCES evaluacion(assessment_id)
);

CREATE INDEX idx_calif_assessment ON calificacion(assessment_id);
CREATE INDEX idx_calif_assessment_publicado ON calificacion(assessment_id, publicado);

CREATE TABLE acta (
    id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    periodo VARCHAR(50) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    window_open_at TIMESTAMP NOT NULL,
    window_close_at TIMESTAMP NOT NULL,
    cerrada_en TIMESTAMP,
    cerrada_por BIGINT,
    CONSTRAINT uk_acta_curso_periodo UNIQUE (curso_id, periodo),
    CONSTRAINT fk_acta_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id)
);

CREATE TABLE acta_item (
    id BIGSERIAL PRIMARY KEY,
    acta_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    eval1 VARCHAR(10),
    eval2 VARCHAR(10),
    eval3 VARCHAR(10),
    eval4 VARCHAR(10),
    recup_target INTEGER,
    recup_nota VARCHAR(10),
    cursada_nota VARCHAR(10),
    final_nota VARCHAR(10),
    asistencia_pct INTEGER NOT NULL DEFAULT 0,
    promocionable BOOLEAN NOT NULL DEFAULT FALSE,
    correlativas_ok BOOLEAN NOT NULL DEFAULT TRUE,
    estado_final VARCHAR(30),
    nota_materia VARCHAR(10),
    CONSTRAINT fk_actaitem_acta FOREIGN KEY (acta_id) REFERENCES acta(id),
    CONSTRAINT uk_actaitem_acta_student UNIQUE (acta_id, student_id)
);

CREATE INDEX idx_actaitem_acta ON acta_item(acta_id);

CREATE TABLE bloque_disponibilidad (
    id BIGSERIAL PRIMARY KEY,
    docente_id BIGINT NOT NULL,
    dia_semana VARCHAR(20) NOT NULL,
    turno VARCHAR(20) NOT NULL,
    modalidad VARCHAR(20) NOT NULL,
    CONSTRAINT fk_disp_docente FOREIGN KEY (docente_id) REFERENCES usuario(docente_id),
    CONSTRAINT uk_disp UNIQUE (docente_id, dia_semana, turno, modalidad)
);

CREATE TABLE bloque_disponibilidad_sedes (
    bloque_id BIGINT NOT NULL,
    sede VARCHAR(100) NOT NULL,
    CONSTRAINT fk_sede_bloque FOREIGN KEY (bloque_id) REFERENCES bloque_disponibilidad(id) ON DELETE CASCADE,
    CONSTRAINT uk_bloque_sede UNIQUE (bloque_id, sede)
);

CREATE TABLE propuesta_dictado (
    id BIGSERIAL PRIMARY KEY,
    docente_id BIGINT NOT NULL,
    materia_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    creada_en TIMESTAMP NOT NULL,
    decidida_en TIMESTAMP,
    CONSTRAINT uk_propuesta_docente_materia UNIQUE (docente_id, materia_id),
    CONSTRAINT fk_propuesta_docente FOREIGN KEY (docente_id) REFERENCES usuario(docente_id)
);

CREATE TABLE registro_idempotencia (
    id BIGSERIAL PRIMARY KEY,
    clave VARCHAR(255) NOT NULL,
    ambito VARCHAR(100) NOT NULL,
    http_status INTEGER NOT NULL,
    respuesta_hash VARCHAR(255),
    creado_en TIMESTAMP NOT NULL,
    CONSTRAINT uk_regidemp_ambito_clave UNIQUE (ambito, clave)
);

CREATE TABLE domain_event_log (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    producer VARCHAR(100) NOT NULL
);

CREATE INDEX idx_event_type ON domain_event_log(event_type);
CREATE INDEX idx_event_occurred_at ON domain_event_log(occurred_at);

CREATE TABLE fecha_clase_calendario (
    id BIGSERIAL PRIMARY KEY,
    curso_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT uk_fechacal_curso_fecha UNIQUE (curso_id, fecha),
    CONSTRAINT fk_fechacal_curso FOREIGN KEY (curso_id) REFERENCES curso(curso_id)
);

CREATE TABLE teacher_notification (
    id BIGSERIAL PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    link VARCHAR(500),
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);


