package com.resgistros.medicos.cita.service;

import java.util.UUID;

import com.resgistros.medicos.cita.dto.CitaFiltro;
import com.resgistros.medicos.cita.dto.CitaRequest;
import com.resgistros.medicos.cita.dto.CitaResponse;
import com.resgistros.medicos.cita.dto.ReprogramarRequest;
import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface CitaService {

    CitaResponse obtenerCita(UUID id);

    PaginationResult<CitaResponse> listPaginated(CitaFiltro filtro);

    CitaResponse reservar(CitaRequest request);

    CitaResponse cambiarEstado(UUID id, EstadoCita nuevo);

    CitaResponse reprogramar(UUID id, ReprogramarRequest request);

}
