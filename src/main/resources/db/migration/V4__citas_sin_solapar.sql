-- ==========================================
-- Ni un doctor ni un paciente pueden tener dos citas a la misma hora.
-- Las citas canceladas no cuentan. Dos citas seguidas (08:00-08:30 y 08:30-09:00) no chocan.
-- ==========================================
CREATE EXTENSION IF NOT EXISTS btree_gist; -- permite usar "=" sobre UUID en una restricción EXCLUDE

ALTER TABLE cita ADD CONSTRAINT ex_cita_doctor_horario EXCLUDE USING gist (
    doctor_id WITH =,
    tstzrange(fecha_hora_inicio, fecha_hora_fin) WITH &&
) WHERE (estado <> 'CANCELADA');

ALTER TABLE cita ADD CONSTRAINT ex_cita_paciente_horario EXCLUDE USING gist (
    paciente_id WITH =,
    tstzrange(fecha_hora_inicio, fecha_hora_fin) WITH &&
) WHERE (estado <> 'CANCELADA');
