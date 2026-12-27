package com.resgistros.medicos.cita.model;

public enum EstadoCita {
    PROGRAMADA,
    CONFIRMADA,
    ATENDIDA,
    CANCELADA,
    NO_ASISTIO;

    /** Una cita abierta todavía se puede confirmar, reprogramar, atender o cancelar. */
    public boolean esAbierta() {
        return this == PROGRAMADA || this == CONFIRMADA;
    }

    public boolean puedePasarA(EstadoCita nuevo) {
        return switch (nuevo) {
            case PROGRAMADA -> false;
            case CONFIRMADA -> this == PROGRAMADA;
            case ATENDIDA, CANCELADA, NO_ASISTIO -> esAbierta();
        };
    }
}
