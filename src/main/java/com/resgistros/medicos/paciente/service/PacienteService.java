package com.resgistros.medicos.paciente.service;

import java.util.UUID;

import com.resgistros.medicos.paciente.dto.PacienteRequest;
import com.resgistros.medicos.paciente.dto.PacienteResponse;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface  PacienteService {

    PacienteResponse obtenerPaciente(UUID id);

    PacienteResponse guardarPaciente(PacienteRequest pacienteRequest);

    PaginationResult<PacienteResponse> listPaginated(PaginationRequest request);

    PacienteResponse modificarPaciente(UUID id, PacienteRequest pacienteRequest);
    
}
