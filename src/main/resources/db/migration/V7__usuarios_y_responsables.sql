-- ==========================================
-- Usuarios que pueden entrar al sistema
-- ==========================================
CREATE TABLE usuario (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    nombre_usuario VARCHAR(50) NOT NULL,
    clave VARCHAR(100) NOT NULL,            -- cifrada con BCrypt, nunca el texto original
    nombre_completo VARCHAR(200) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    doctor_id UUID NULL,                    -- solo para el rol DOCTOR
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    version_token INTEGER NOT NULL DEFAULT 0, -- sube al cambiar la clave y anula los tokens anteriores
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uq_usuario_nombre UNIQUE (nombre_usuario),
    CONSTRAINT uq_usuario_doctor UNIQUE (doctor_id),
    CONSTRAINT fk_usuario_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT ck_usuario_nombre_minusculas CHECK (nombre_usuario = LOWER(nombre_usuario)),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN', 'SECRETARIA', 'TRIAJE', 'DOCTOR')),
    CONSTRAINT ck_usuario_doctor CHECK ((rol = 'DOCTOR') = (doctor_id IS NOT NULL))
);

-- ==========================================
-- Quién hizo cada cosa. Quedan en NULL los registros anteriores a los usuarios
-- ==========================================
ALTER TABLE triaje
    ADD COLUMN registrado_por UUID NULL,
    ADD COLUMN modificado_por UUID NULL,
    ADD CONSTRAINT fk_triaje_registrado_por FOREIGN KEY (registrado_por) REFERENCES usuario(id),
    ADD CONSTRAINT fk_triaje_modificado_por FOREIGN KEY (modificado_por) REFERENCES usuario(id);

ALTER TABLE consulta
    ADD COLUMN iniciado_por UUID NULL,
    ADD COLUMN modificado_por UUID NULL,
    ADD COLUMN finalizado_por UUID NULL,
    ADD CONSTRAINT fk_consulta_iniciado_por FOREIGN KEY (iniciado_por) REFERENCES usuario(id),
    ADD CONSTRAINT fk_consulta_modificado_por FOREIGN KEY (modificado_por) REFERENCES usuario(id),
    ADD CONSTRAINT fk_consulta_finalizado_por FOREIGN KEY (finalizado_por) REFERENCES usuario(id);
