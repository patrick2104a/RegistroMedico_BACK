package com.resgistros.medicos.consulta.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** El doctor, la historia y el triaje los obtiene el back a partir de la cita. */
@Data
public class IniciarConsultaRequest {

    @NotNull(message = "El id de la cita es obligatorio")
    private UUID citaId;

    @NotBlank(message = "El motivo de la consulta es obligatorio")
    @Size(max = 300, message = "El motivo no debe superar los 300 caracteres")
    private String motivoConsulta;

}
