package com.resgistros.medicos.usuario.model;

public enum Rol {
    /** Puede hacer todo. */
    ADMIN,
    /** Pacientes, doctores, horarios y citas. */
    SECRETARIA,
    /** Enfermera o técnico: registra los signos vitales. */
    TRIAJE,
    /** Atiende sus propias consultas y puede leer las de otros doctores. */
    DOCTOR
}
