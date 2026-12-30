package com.resgistros.medicos.triaje.service;

import java.util.UUID;

import com.resgistros.medicos.triaje.dto.MedidasRequest;
import com.resgistros.medicos.triaje.dto.TriajeRequest;
import com.resgistros.medicos.triaje.dto.TriajeResponse;

public interface TriajeService {

    TriajeResponse registrar(TriajeRequest request);

    TriajeResponse obtenerPorCita(UUID citaId);

    TriajeResponse modificar(UUID id, MedidasRequest request);

}
