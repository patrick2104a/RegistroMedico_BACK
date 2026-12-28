package com.resgistros.medicos.doctor.dto;

import java.util.UUID;

import com.resgistros.medicos.persona.dto.PersonaResponse;

import lombok.Data;

@Data 
public class DoctorResponse {

    private UUID id;
    private PersonaResponse personaResponse;
    private String numeroColegiatura;
    private String especialidad;
    private boolean activo;
    
}
