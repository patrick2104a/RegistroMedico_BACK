package com.resgistros.medicos.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClaveRequest {

    @NotBlank(message = "La clave es obligatoria")
    private String clave;

}
