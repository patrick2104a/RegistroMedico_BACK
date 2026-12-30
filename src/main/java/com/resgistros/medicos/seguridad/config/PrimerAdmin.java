package com.resgistros.medicos.seguridad.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.resgistros.medicos.usuario.dto.UsuarioRequest;
import com.resgistros.medicos.usuario.model.Rol;
import com.resgistros.medicos.usuario.repositories.UsuarioRepositorie;
import com.resgistros.medicos.usuario.service.UsuarioService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Crea el primer administrador al arrancar. Si ya existe alguno, no hace nada. */
@Component
@RequiredArgsConstructor
@Slf4j
public class PrimerAdmin implements ApplicationRunner {

    @Value("${app.seguridad.admin-usuario}")
    private String nombreUsuario;

    @Value("${app.seguridad.admin-clave}")
    private String clave;

    private final UsuarioRepositorie usuarioRepositorie;
    private final UsuarioService usuarioService;

    @Override
    public void run(ApplicationArguments args) {

        if (usuarioRepositorie.existsByRol(Rol.ADMIN))
            return;

        if (nombreUsuario.isBlank() || clave.isBlank())
            throw new IllegalStateException(
                    "No hay ningun administrador. Defina ADMIN_USERNAME y ADMIN_PASSWORD para crear el primero");

        UsuarioRequest request = new UsuarioRequest();
        request.setNombreUsuario(nombreUsuario.trim());
        request.setClave(clave);
        request.setNombreCompleto("Administrador");
        request.setRol(Rol.ADMIN);
        usuarioService.crear(request);

        log.info("Se creo el primer administrador");
    }

}
