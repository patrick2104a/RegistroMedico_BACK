package com.resgistros.medicos.usuario.dto;

import java.util.UUID;

import com.resgistros.medicos.usuario.model.Rol;
import com.resgistros.medicos.usuario.model.Usuario;

import lombok.Data;

@Data
public class UsuarioResponse {

    private UUID id;
    private String nombreUsuario;
    private String nombreCompleto;
    private Rol rol;
    private UUID doctorId;
    private boolean activo;

    public static UsuarioResponse de(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.setId(usuario.getId());
        response.setNombreUsuario(usuario.getNombreUsuario());
        response.setNombreCompleto(usuario.getNombreCompleto());
        response.setRol(usuario.getRol());
        response.setDoctorId(usuario.getDoctor() == null ? null : usuario.getDoctor().getId());
        response.setActivo(usuario.isActivo());
        return response;
    }

}
