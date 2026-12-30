package com.resgistros.medicos.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/** Para crear: los datos más el nombre para entrar y la clave inicial. */
@Getter
@Setter
public class UsuarioRequest extends UsuarioDatosRequest {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Pattern(regexp = "[A-Za-z0-9._-]{3,50}|\\s*", message = "El nombre de usuario debe tener de 3 a 50 letras, numeros, puntos o guiones, sin espacios")
    private String nombreUsuario;

    @NotBlank(message = "La clave es obligatoria")
    private String clave;

}
