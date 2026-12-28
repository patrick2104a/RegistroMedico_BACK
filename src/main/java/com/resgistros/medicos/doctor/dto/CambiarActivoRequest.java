package com.resgistros.medicos.doctor.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambiarActivoRequest {

    @NotNull(message = "Debe indicar si el doctor esta activo")
    private Boolean activo;

}
