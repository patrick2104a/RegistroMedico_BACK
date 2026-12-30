package com.resgistros.medicos.usuario.dto;

import java.util.UUID;

import com.resgistros.medicos.usuario.model.Rol;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Lo que se puede modificar de un usuario. */
@Getter
@Setter
public class UsuarioDatosRequest {

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 200, message = "El nombre completo no debe superar los 200 caracteres")
    private String nombreCompleto;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

    // Obligatorio solo si el rol es DOCTOR
    private UUID doctorId;

}
