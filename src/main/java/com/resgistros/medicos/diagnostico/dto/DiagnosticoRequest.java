package com.resgistros.medicos.diagnostico.dto;

import com.resgistros.medicos.diagnostico.model.TipoDiagnostico;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DiagnosticoRequest {

    @NotNull(message = "El id del cie10 es obligatorio")
    private Integer cie10Id;

    @NotNull(message = "Indique si es el diagnostico principal")
    private Boolean esPrincipal;

    @NotNull(message = "El tipo de diagnostico es obligatorio")
    private TipoDiagnostico tipoDiagnostico;

    @Size(max = 300, message = "La observacion no debe superar los 300 caracteres")
    private String observacion;

}
