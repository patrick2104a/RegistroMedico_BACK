package com.resgistros.medicos.historia.service;

import java.util.UUID;

import com.resgistros.medicos.historia.dto.HistoriaRequest;
import com.resgistros.medicos.historia.dto.HistoriaResponse;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface HistoriaService {

    HistoriaResponse obtenerHistoria(UUID id);

    HistoriaResponse guardarHistoria(HistoriaRequest historiaRequest);

    /** Devuelve la historia del paciente y, si todavía no tiene, la crea. */
    HistoriaClinica obtenerOCrear(UUID pacienteId);

    PaginationResult<HistoriaResponse> listPaginated(PaginationRequest request);

}
