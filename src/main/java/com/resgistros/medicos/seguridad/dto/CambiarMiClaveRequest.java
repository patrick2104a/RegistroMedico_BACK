package com.resgistros.medicos.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CambiarMiClaveRequest {

    @NotBlank(message = "La clave actual es obligatoria")
    private String claveActual;

    @NotBlank(message = "La clave nueva es obligatoria")
    private String claveNueva;

}
