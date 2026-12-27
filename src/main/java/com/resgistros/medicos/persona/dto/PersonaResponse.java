package com.resgistros.medicos.persona.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data 
public class PersonaResponse {

    private UUID id;
    private String numeroDocumento;
    private String nombres;
    private String apellidos;
    private String sexo;
    private LocalDate fechaNacimiento;
    private String telefono;
    private String correo;
    private String direccion;
    
}
