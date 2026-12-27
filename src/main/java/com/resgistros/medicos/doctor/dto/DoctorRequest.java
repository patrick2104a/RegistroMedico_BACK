package com.resgistros.medicos.doctor.dto;

import com.resgistros.medicos.persona.dto.PersonaRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data 
public class DoctorRequest {

    @Valid
    @NotNull(message = "Los datos de la persona son obligatorios")
    private PersonaRequest personaRequest;
    @NotBlank(message = "El numero de colegiatura es obligatorio")
    @Size(max = 30, message = "El numero de colegiatura no debe superar los 30 caracteres")
    private String numeroColegiatura;
    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 120, message = "La especialidad no debe superar los 120 caracteres")
    private String especialidad;
    
}
