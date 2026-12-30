package com.resgistros.medicos.triaje.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Para registrar: la cita más las medidas. La historia la busca el back con el paciente de la cita. */
@Getter
@Setter
public class TriajeRequest extends MedidasRequest {

    @NotNull(message = "El id de la cita es obligatorio")
    private UUID citaId;

}
