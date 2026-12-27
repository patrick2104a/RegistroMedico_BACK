package com.resgistros.medicos.persona.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data 
public class PersonaRequest {

    
    @NotBlank(message = "El numero de documento es obligatorio")
    @Size(max = 20, message = "El numero de documento no debe superar los 20 caracteres")
    private String numeroDocumento;
    @NotBlank(message = "El campo nombres es obligatorio")
    @Size(max = 200, message = "El campo nombres no debe superar los 200 caracteres")
    private String nombres;
    @NotBlank(message = "El campo apellidos es obligatorio")
    @Size(max = 200, message = "El campo apellidos no debe superar los 200 caracteres")
    private String apellidos;
    @Size(max = 20, message = "El sexo no debe superar los 20 caracteres")
    private String sexo;
    private LocalDate fechaNacimiento;
    @Size(max = 20, message = "El telefono no debe superar los 20 caracteres")
    private String telefono;
    @Email(message = "El correo no tiene un formato valido")
    @Size(max = 200, message = "El correo no debe superar los 200 caracteres")
    private String correo;
    @Size(max = 250, message = "La direccion no debe superar los 250 caracteres")
    private String direccion;
    
}
