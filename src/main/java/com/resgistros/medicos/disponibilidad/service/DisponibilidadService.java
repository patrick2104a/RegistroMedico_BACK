package com.resgistros.medicos.disponibilidad.service;

import java.util.List;
import java.util.UUID;

import com.resgistros.medicos.disponibilidad.dto.DisponibilidadRequest;
import com.resgistros.medicos.disponibilidad.dto.DisponibilidadResponse;

public interface DisponibilidadService {

    List<DisponibilidadResponse> listar(UUID doctorId);

    /** Agrega todos los horarios o, si alguno no es válido, ninguno. */
    List<DisponibilidadResponse> guardar(UUID doctorId, List<DisponibilidadRequest> requests);

    DisponibilidadResponse modificar(UUID doctorId, UUID id, DisponibilidadRequest request);

    void desactivar(UUID doctorId, UUID id);

}
