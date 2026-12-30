package com.resgistros.medicos.diagnostico.model;

public enum TipoDiagnostico {
    /** El doctor lo sospecha. */
    PRESUNTIVO,
    /** Está confirmado. */
    DEFINITIVO,
    /** Ya se diagnosticó antes y el paciente vuelve por lo mismo. */
    REPETITIVO
}
