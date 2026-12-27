-- ==========================================
-- Correlativos para codigo_paciente (P001...) y codigo_historia (H001...)
-- Cada secuencia continúa después del código más alto ya registrado.
-- ==========================================
CREATE SEQUENCE seq_codigo_paciente;
CREATE SEQUENCE seq_codigo_historia;

SELECT setval(
    'seq_codigo_paciente',
    COALESCE(MAX(substring(codigo_paciente FROM '^P([0-9]+)$')::BIGINT), 0) + 1,
    FALSE
) FROM paciente;

SELECT setval(
    'seq_codigo_historia',
    COALESCE(MAX(substring(codigo_historia FROM '^H([0-9]+)$')::BIGINT), 0) + 1,
    FALSE
) FROM historia_clinica;
