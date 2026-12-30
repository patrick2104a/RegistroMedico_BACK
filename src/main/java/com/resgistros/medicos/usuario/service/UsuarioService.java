package com.resgistros.medicos.usuario.service;

import java.util.List;
import java.util.UUID;

import com.resgistros.medicos.usuario.dto.UsuarioDatosRequest;
import com.resgistros.medicos.usuario.dto.UsuarioRequest;
import com.resgistros.medicos.usuario.dto.UsuarioResponse;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse crear(UsuarioRequest request);

    UsuarioResponse modificar(UUID id, UsuarioDatosRequest request);

    UsuarioResponse cambiarEstado(UUID id, boolean activo);

    /** El administrador pone una clave nueva, por ejemplo si la persona la olvidó. */
    void restablecerClave(UUID id, String clave);

    /** Cada persona cambia la suya. */
    void cambiarMiClave(String claveActual, String claveNueva);

    UsuarioResponse obtenerMisDatos();

}
