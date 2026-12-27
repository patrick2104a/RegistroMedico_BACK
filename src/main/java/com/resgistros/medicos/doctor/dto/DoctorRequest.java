package com.resgistros.medicos.doctor.dto;

import com.resgistros.medicos.persona.dto.PersonaRequest;

import lombok.Data;

@Data 
public class DoctorRequest {

    private PersonaRequest personaRequest;
    private String numeroColegiatura;
    private String especialidad;
    
}
