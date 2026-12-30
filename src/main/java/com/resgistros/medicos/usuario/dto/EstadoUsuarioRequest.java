package com.resgistros.medicos.usuario.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EstadoUsuarioRequest {

    @NotNull(message = "Indique si el usuario esta activo")
    private Boolean activo;

}
