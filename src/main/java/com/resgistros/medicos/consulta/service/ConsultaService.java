package com.resgistros.medicos.consulta.service;

import java.util.UUID;

import com.resgistros.medicos.consulta.dto.ConsultaRequest;
import com.resgistros.medicos.consulta.dto.ConsultaResponse;
import com.resgistros.medicos.consulta.dto.IniciarConsultaRequest;

public interface ConsultaService {

    ConsultaResponse iniciar(IniciarConsultaRequest request);

    ConsultaResponse obtenerConsulta(UUID id);

    ConsultaResponse obtenerPorCita(UUID citaId);

    ConsultaResponse modificar(UUID id, ConsultaRequest request);

    ConsultaResponse finalizar(UUID id);

}
