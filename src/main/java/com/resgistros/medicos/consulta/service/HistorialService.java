package com.resgistros.medicos.consulta.service;

import java.util.UUID;

import com.resgistros.medicos.consulta.dto.ConsultaResumen;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface HistorialService {

    PaginationResult<ConsultaResumen> listar(UUID pacienteId, Integer pageNumber, Integer pageSize);

}
