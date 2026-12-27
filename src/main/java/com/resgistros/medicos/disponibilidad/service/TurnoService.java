package com.resgistros.medicos.disponibilidad.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.resgistros.medicos.disponibilidad.dto.TurnoResponse;

public interface TurnoService {

    /** Turnos que todavía se pueden reservar con el doctor en esa fecha. */
    List<TurnoResponse> listarLibres(UUID doctorId, LocalDate fecha);

}
