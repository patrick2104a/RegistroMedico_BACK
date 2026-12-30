package com.resgistros.medicos.seguridad.service;

import java.time.Clock;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.seguridad.dto.LoginRequest;
import com.resgistros.medicos.seguridad.dto.LoginResponse;
import com.resgistros.medicos.shared.exception.UnauthorizedException;
import com.resgistros.medicos.usuario.dto.UsuarioResponse;
import com.resgistros.medicos.usuario.model.Usuario;
import com.resgistros.medicos.usuario.repositories.UsuarioRepositorie;

@Service
public class AuthServiceImp implements AuthService {

    private final UsuarioRepositorie usuarioRepositorie;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final Clock clock;
    private final String claveFalsa;

    public AuthServiceImp(UsuarioRepositorie usuarioRepositorie, PasswordEncoder passwordEncoder,
            TokenService tokenService, Clock clock) {
        this.usuarioRepositorie = usuarioRepositorie;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.clock = clock;
        this.claveFalsa = passwordEncoder.encode("no-es-la-clave-de-nadie");
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepositorie
                .findByNombreUsuario(request.getNombreUsuario().trim().toLowerCase(Locale.ROOT))
                .orElse(null);

        // Si el usuario no existe se compara igual con una clave falsa. Así la respuesta tarda
        // lo mismo y nadie puede averiguar qué usuarios existen
        boolean claveCorrecta = passwordEncoder.matches(request.getClave(),
                usuario == null ? claveFalsa : usuario.getClave());

        // El mismo mensaje en los tres casos, por el mismo motivo
        if (usuario == null || !claveCorrecta || !usuario.isActivo())
            throw new UnauthorizedException("Usuario o clave incorrectos");

        Jwt token = tokenService.generar(usuario);

        LoginResponse response = new LoginResponse();
        response.setToken(token.getTokenValue());
        response.setExpiraEn(token.getExpiresAt().atZone(clock.getZone()).toLocalDateTime());
        response.setUsuario(UsuarioResponse.de(usuario));
        return response;
    }

}
