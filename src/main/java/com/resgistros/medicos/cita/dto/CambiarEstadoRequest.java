package com.resgistros.medicos.cita.dto;

import com.resgistros.medicos.cita.model.EstadoCita;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambiarEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoCita estado;

}
