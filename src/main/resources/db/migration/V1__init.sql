-- ==========================================
-- 1. PERSONA (Datos básicos compartidos)
-- ==========================================
CREATE TABLE persona (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    numero_documento VARCHAR(20) NOT NULL,
    nombres VARCHAR(200) NOT NULL,
    apellidos VARCHAR(200) NOT NULL,
    sexo VARCHAR(20) NULL,
    fecha_nacimiento DATE NULL,
    telefono VARCHAR(20) NULL,
    correo VARCHAR(200) NULL,
    direccion VARCHAR(250) NULL,

    CONSTRAINT pk_persona PRIMARY KEY (id),
    CONSTRAINT uq_persona_documento UNIQUE (numero_documento)
);

-- ==========================================
-- 2. PACIENTE (Rol clínico / comparte ID con persona)
-- ==========================================
CREATE TABLE paciente (
    id UUID NOT NULL,
    persona_id UUID NOT NULL,   
    codigo_paciente VARCHAR(30) NOT NULL,

    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT fk_paciente_persona FOREIGN KEY (persona_id) REFERENCES persona(id),
    CONSTRAINT uq_paciente_codigo UNIQUE (codigo_paciente),
    CONSTRAINT uq_paciente_persona UNIQUE (persona_id)
);

-- ==========================================
-- 3. DOCTOR (Rol profesional / comparte ID con persona)
-- ==========================================
CREATE TABLE doctor (
    id UUID NOT NULL,
    persona_id UUID NOT NULL,
    numero_colegiatura VARCHAR(30) NOT NULL,
    especialidad VARCHAR(120) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_doctor PRIMARY KEY (id),
    CONSTRAINT fk_doctor_persona FOREIGN KEY (persona_id) REFERENCES persona(id),
    CONSTRAINT uq_doctor_colegiatura UNIQUE (numero_colegiatura),
    CONSTRAINT uq_doctor_persona UNIQUE (persona_id)
);

-- ==========================================
-- 4. HISTORIA CLINICA (Una por paciente, con código legible ej. H001)
-- ==========================================
CREATE TABLE historia_clinica (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    paciente_id UUID NOT NULL,
    codigo_historia VARCHAR(50) NOT NULL,
    fecha_apertura DATE NOT NULL DEFAULT CURRENT_DATE,
    observaciones TEXT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_historia_clinica PRIMARY KEY (id),
    CONSTRAINT uq_historia_clinica_paciente UNIQUE (paciente_id),
    CONSTRAINT uq_historia_clinica_codigo UNIQUE (codigo_historia),
    CONSTRAINT fk_historia_clinica_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
);

-- ==========================================
-- 5. DISPONIBILIDAD DEL DOCTOR (Días y rangos horarios habituales)
-- ==========================================
CREATE TABLE disponibilidad_doctor (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL,
    dia_semana SMALLINT NOT NULL, -- 1 = Lunes ... 7 = Domingo
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    duracion_minutos INTEGER NOT NULL DEFAULT 30,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_disponibilidad_doctor PRIMARY KEY (id),
    CONSTRAINT fk_disp_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT ck_disp_dia_semana CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_disp_rango_hora CHECK (hora_fin > hora_inicio),
    CONSTRAINT ck_disp_duracion CHECK (duracion_minutos > 0)
);

-- ==========================================
-- 6. EXCEPCION DE DISPONIBILIDAD (Feriados, ausencias o cambios puntuales)
-- ==========================================
CREATE TABLE excepcion_disponibilidad_doctor (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL,
    fecha DATE NOT NULL,
    bloqueado BOOLEAN NOT NULL DEFAULT TRUE,
    hora_inicio TIME NULL,
    hora_fin TIME NULL,
    motivo VARCHAR(250) NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_excepcion_disponibilidad_doctor PRIMARY KEY (id),
    CONSTRAINT fk_excep_disp_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT ck_excep_rango_hora CHECK (
        (hora_inicio IS NULL AND hora_fin IS NULL) OR
        (hora_inicio IS NOT NULL AND hora_fin IS NOT NULL AND hora_fin > hora_inicio)
    ),
    CONSTRAINT ck_excep_bloqueo_logica CHECK (
        (bloqueado = TRUE AND hora_inicio IS NULL AND hora_fin IS NULL) OR
        (bloqueado = FALSE AND hora_inicio IS NOT NULL AND hora_fin IS NOT NULL)
    )
);

-- ==========================================
-- 7. CITA (Reserva concreta de un paciente con un doctor)
-- ==========================================
CREATE TABLE cita (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    paciente_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    disponibilidad_id UUID NULL,
    fecha_hora_inicio TIMESTAMPTZ NOT NULL,
    fecha_hora_fin TIMESTAMPTZ NOT NULL,
    motivo VARCHAR(300) NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PROGRAMADA',
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    CONSTRAINT fk_cita_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT fk_cita_disponibilidad FOREIGN KEY (disponibilidad_id) REFERENCES disponibilidad_doctor(id),
    CONSTRAINT ck_cita_rango CHECK (fecha_hora_fin > fecha_hora_inicio),
    CONSTRAINT ck_cita_estado CHECK (
        estado IN ('PROGRAMADA', 'CONFIRMADA', 'ATENDIDA', 'CANCELADA', 'NO_ASISTIO')
    )
);

-- ==========================================
-- 8. TRIAJE (Signos vitales y motivo inicial antes o al inicio de la atención)
-- ==========================================
CREATE TABLE triaje (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    historia_clinica_id UUID NOT NULL,
    cita_id UUID NULL,
    frecuencia_cardiaca SMALLINT NULL,
    presion_arterial VARCHAR(20) NULL,
    frecuencia_respiratoria SMALLINT NULL,
    temperatura NUMERIC(4,1) NULL,
    saturacion_o2 SMALLINT NULL,
    peso_kg NUMERIC(5,2) NULL,
    talla_m NUMERIC(4,2) NULL,
    motivo_consulta VARCHAR(300) NULL,
    fecha_registro TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_triaje PRIMARY KEY (id),
    CONSTRAINT uq_triaje_cita UNIQUE (cita_id),
    CONSTRAINT fk_triaje_historia FOREIGN KEY (historia_clinica_id) REFERENCES historia_clinica(id),
    CONSTRAINT fk_triaje_cita FOREIGN KEY (cita_id) REFERENCES cita(id)
);

-- ==========================================
-- 9. CONSULTA (Atención clínica registrada en la historia del paciente)
-- ==========================================
CREATE TABLE consulta (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    historia_clinica_id UUID NOT NULL,
    cita_id UUID NULL,
    triaje_id UUID NULL,
    doctor_id UUID NOT NULL,
    fecha_atencion TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    motivo_consulta VARCHAR(300) NOT NULL,
    anamnesis TEXT NULL,
    examen_fisico TEXT NULL,
    examen_auxiliar TEXT NULL,
    tratamiento TEXT NULL,
    observaciones TEXT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_consulta PRIMARY KEY (id),
    CONSTRAINT uq_consulta_cita UNIQUE (cita_id),
    CONSTRAINT uq_consulta_triaje UNIQUE (triaje_id),
    CONSTRAINT fk_consulta_historia FOREIGN KEY (historia_clinica_id) REFERENCES historia_clinica(id),
    CONSTRAINT fk_consulta_cita FOREIGN KEY (cita_id) REFERENCES cita(id),
    CONSTRAINT fk_consulta_triaje FOREIGN KEY (triaje_id) REFERENCES triaje(id),
    CONSTRAINT fk_consulta_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id)
);

-- ==========================================
-- 10. CIE-10 (Catálogo de diagnósticos; omite si ya creaste esta tabla)
-- ==========================================
CREATE TABLE IF NOT EXISTS cie10 (
    id SERIAL NOT NULL,
    clave VARCHAR(20) NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    grupo VARCHAR(200) NULL,

    CONSTRAINT pk_cie10 PRIMARY KEY (id),
    CONSTRAINT uq_cie10_clave UNIQUE (clave)
);

-- ==========================================
-- 11. CONSULTA_DIAGNOSTICO (Varios diagnósticos CIE-10 por consulta)
-- ==========================================
CREATE TABLE consulta_diagnostico (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    consulta_id UUID NOT NULL,
    cie10_id INTEGER NOT NULL,
    es_principal BOOLEAN NOT NULL DEFAULT FALSE,
    tipo_diagnostico VARCHAR(20) NOT NULL DEFAULT 'DEFINITIVO',
    observacion VARCHAR(300) NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_consulta_diagnostico PRIMARY KEY (id),
    CONSTRAINT uq_consulta_cie10 UNIQUE (consulta_id, cie10_id),
    CONSTRAINT fk_cd_consulta FOREIGN KEY (consulta_id) REFERENCES consulta(id),
    CONSTRAINT fk_cd_cie10 FOREIGN KEY (cie10_id) REFERENCES cie10(id),
    CONSTRAINT ck_cd_tipo CHECK (
        tipo_diagnostico IN ('PRESUNTIVO', 'DEFINITIVO', 'REPETITIVO')
    )
);

-- ==========================================
-- ÍNDICES RECOMENDADOS
-- ==========================================
CREATE INDEX idx_disp_doctor_dia ON disponibilidad_doctor (doctor_id, dia_semana);
CREATE INDEX idx_excep_doctor_fecha ON excepcion_disponibilidad_doctor (doctor_id, fecha);
CREATE INDEX idx_cita_doctor_inicio_fin ON cita (doctor_id, fecha_hora_inicio, fecha_hora_fin);
CREATE INDEX idx_cita_paciente ON cita (paciente_id);
CREATE INDEX idx_triaje_historia ON triaje (historia_clinica_id);
CREATE INDEX idx_consulta_historia ON consulta (historia_clinica_id);
CREATE INDEX idx_consulta_doctor ON consulta (doctor_id);
CREATE INDEX idx_cie10_clave ON cie10 (clave);
CREATE INDEX idx_cie10_descripcion ON cie10 (descripcion);
CREATE INDEX idx_cd_consulta ON consulta_diagnostico (consulta_id);
CREATE INDEX idx_cd_cie10 ON consulta_diagnostico (cie10_id);