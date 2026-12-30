package com.resgistros.medicos.seguridad.service;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.resgistros.medicos.shared.exception.ForbiddenException;
import com.resgistros.medicos.shared.exception.UnauthorizedException;
import com.resgistros.medicos.usuario.model.Rol;
import com.resgistros.medicos.usuario.model.Usuario;
import com.resgistros.medicos.usuario.repositories.UsuarioRepositorie;

import lombok.RequiredArgsConstructor;

/** Para que los servicios sepan quién está haciendo la petición. */
@Component
@RequiredArgsConstructor
public class UsuarioActual {

    private final UsuarioRepositorie usuarioRepositorie;

    public Sesion obtener() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null || !(autenticacion.getPrincipal() instanceof Sesion sesion))
            throw new UnauthorizedException("Inicie sesion para continuar");

        return sesion;
    }

    /** Para guardarlo como responsable de un registro. */
    public Usuario comoEntidad() {
        return usuarioRepositorie.getReferenceById(obtener().id());
    }

    /** Un doctor solo trabaja con lo suyo. Los demás roles ya los controla SecurityConfig. */
    public void validarDoctor(UUID doctorId, String mensaje) {
        Sesion sesion = obtener();

        if (sesion.rol() == Rol.DOCTOR && !doctorId.equals(sesion.doctorId()))
            throw new ForbiddenException(mensaje);
    }

}
