package com.resgistros.medicos.diagnostico.service;

import java.util.List;
import java.util.UUID;

import com.resgistros.medicos.diagnostico.dto.DiagnosticoRequest;
import com.resgistros.medicos.diagnostico.dto.DiagnosticoResponse;

public interface DiagnosticoService {

    List<DiagnosticoResponse> listar(UUID consultaId);

    DiagnosticoResponse agregar(UUID consultaId, DiagnosticoRequest request);

    void eliminar(UUID consultaId, UUID id);

}
