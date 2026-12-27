-- ==========================================
-- Excepciones de disponibilidad: tres casos posibles
--   bloqueado = TRUE,  sin horas -> no atiende según su horario habitual ese día
--   bloqueado = TRUE,  con horas -> no atiende en ese tramo
--   bloqueado = FALSE, con horas -> atiende horas adicionales ese día
-- ==========================================
ALTER TABLE excepcion_disponibilidad_doctor
    ADD COLUMN duracion_minutos INTEGER NULL; -- duración de cada cita en las horas adicionales

UPDATE excepcion_disponibilidad_doctor SET duracion_minutos = 30 WHERE bloqueado = FALSE;

ALTER TABLE excepcion_disponibilidad_doctor
    DROP CONSTRAINT ck_excep_bloqueo_logica;

ALTER TABLE excepcion_disponibilidad_doctor
    ADD CONSTRAINT ck_excep_bloqueo_logica CHECK (
        (bloqueado = TRUE AND duracion_minutos IS NULL) OR
        (bloqueado = FALSE AND hora_inicio IS NOT NULL AND hora_fin IS NOT NULL
            AND duracion_minutos IS NOT NULL AND duracion_minutos > 0)
    );
