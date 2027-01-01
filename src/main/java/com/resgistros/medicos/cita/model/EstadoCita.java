package com.resgistros.medicos.cita.model;

public enum EstadoCita {
    PROGRAMADA,
    CONFIRMADA,
    ATENDIDA,
    CANCELADA,
    NO_ASISTIO;

    /** Una cita abierta todavía se puede reprogramar o cancelar; para atenderla debe estar CONFIRMADA. */
    public boolean esAbierta() {
        return this == PROGRAMADA || this == CONFIRMADA;
    }

    public boolean puedePasarA(EstadoCita nuevo) {
        return switch (nuevo) {
            case PROGRAMADA -> false;
            case CONFIRMADA -> this == PROGRAMADA;
            case ATENDIDA -> this == CONFIRMADA;
            case CANCELADA, NO_ASISTIO -> esAbierta();
        };
    }
}
