-- ==========================================
-- Estado de la consulta
--   EN_CURSO   -> el doctor todavía puede modificarla
--   FINALIZADA -> cerrada: ya no se modifica y guarda cuándo se cerró
-- ==========================================
ALTER TABLE consulta
    ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'EN_CURSO',
    ADD COLUMN finalizado_en TIMESTAMPTZ NULL;

ALTER TABLE consulta ADD CONSTRAINT ck_consulta_estado CHECK (
    (estado = 'EN_CURSO' AND finalizado_en IS NULL) OR
    (estado = 'FINALIZADA' AND finalizado_en IS NOT NULL)
);

-- ==========================================
-- Una consulta puede tener varios diagnósticos, pero solo uno principal
-- ==========================================
CREATE UNIQUE INDEX uq_consulta_diagnostico_principal
    ON consulta_diagnostico (consulta_id)
    WHERE es_principal;

ALTER TABLE triaje
    ADD CONSTRAINT chk_fc CHECK (frecuencia_cardiaca BETWEEN 20 AND 300),
    ADD CONSTRAINT chk_fr CHECK (frecuencia_respiratoria BETWEEN 5 AND 100),
    ADD CONSTRAINT chk_temp CHECK (temperatura BETWEEN 30.0 AND 45.0),
    ADD CONSTRAINT chk_spo2 CHECK (saturacion_o2 BETWEEN 0 AND 100),
    ADD CONSTRAINT chk_peso CHECK (peso_kg > 0 AND peso_kg <= 500),
    ADD CONSTRAINT chk_talla CHECK (talla_m > 0.20 AND talla_m <= 2.60),
    ADD CONSTRAINT chk_pa_formato CHECK (presion_arterial ~ '^[0-9]{2,3}/[0-9]{2,3}$');

