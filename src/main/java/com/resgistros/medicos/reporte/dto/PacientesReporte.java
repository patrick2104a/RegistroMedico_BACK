package com.resgistros.medicos.reporte.dto;

/**
 * Cada paciente cuenta una vez, aunque haya venido varias.
 * Es nuevo si su primera atención en la clínica, con cualquier doctor, fue en esas fechas.
 */
public record PacientesReporte(long atendidos, long nuevos, long continuadores) {
}
