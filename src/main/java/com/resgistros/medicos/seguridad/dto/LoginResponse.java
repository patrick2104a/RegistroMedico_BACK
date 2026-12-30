package com.resgistros.medicos.seguridad.dto;

import java.time.LocalDateTime;

import com.resgistros.medicos.usuario.dto.UsuarioResponse;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private LocalDateTime expiraEn;
    private UsuarioResponse usuario;

}
