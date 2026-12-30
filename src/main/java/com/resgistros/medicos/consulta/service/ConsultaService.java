package com.resgistros.medicos.consulta.service;

import java.util.UUID;

import com.resgistros.medicos.consulta.dto.ConsultaRequest;
import com.resgistros.medicos.consulta.dto.ConsultaResponse;
import com.resgistros.medicos.consulta.dto.IniciarConsultaRequest;
import com.resgistros.medicos.consulta.model.Consulta;

public interface ConsultaService {

    ConsultaResponse iniciar(IniciarConsultaRequest request);

    ConsultaResponse obtenerConsulta(UUID id);

    ConsultaResponse obtenerPorCita(UUID citaId);

    ConsultaResponse modificar(UUID id, ConsultaRequest request);

    ConsultaResponse finalizar(UUID id);

    /**
     * Bloquea la consulta para modificarla. Comprueba que no esté finalizada y, si quien
     * la modifica es un doctor, que sea suya.
     * Se llama desde un método con @Transactional: el bloqueo dura hasta que ese método termina.
     */
    Consulta bloquearEnCurso(UUID id);

}
