package com.resgistros.medicos.paciente.dto;

import java.util.UUID;

import com.resgistros.medicos.persona.dto.PersonaResponse;

import lombok.Data;

@Data 
public class PacienteResponse {

    private UUID id;
    private PersonaResponse personaResponse;
    private String codigoPaciente;
    
    
}
