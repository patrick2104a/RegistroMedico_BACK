package com.resgistros.medicos.disponibilidad.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.resgistros.medicos.disponibilidad.dto.ExcepcionRequest;
import com.resgistros.medicos.disponibilidad.dto.ExcepcionResponse;

public interface ExcepcionService {

    /** Sin fechas, devuelve desde hoy hasta un año después. */
    List<ExcepcionResponse> listar(UUID doctorId, LocalDate desde, LocalDate hasta);

    /** Guarda todas las excepciones o, si alguna no es válida, ninguna. */
    List<ExcepcionResponse> guardar(UUID doctorId, List<ExcepcionRequest> requests);

    void eliminar(UUID doctorId, UUID id);

}
