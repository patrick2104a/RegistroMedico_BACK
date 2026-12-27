package com.resgistros.medicos.paciente.dto;

import com.resgistros.medicos.persona.dto.PersonaRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class PacienteRequest {

    @Valid
    @NotNull(message = "Los datos de la persona son obligatorios")
    private PersonaRequest personaRequest;
    
}
