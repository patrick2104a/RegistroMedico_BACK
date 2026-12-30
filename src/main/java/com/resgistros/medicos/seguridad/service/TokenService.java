package com.resgistros.medicos.seguridad.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Service;

import com.resgistros.medicos.usuario.model.Usuario;
import com.resgistros.medicos.usuario.repositories.UsuarioRepositorie;

@Service
public class TokenService {

    private static final String VERSION = "version";

    private final JwtEncoder jwtEncoder;
    private final UsuarioRepositorie usuarioRepositorie;
    private final Clock clock;
    private final Duration duracion;

    public TokenService(JwtEncoder jwtEncoder, UsuarioRepositorie usuarioRepositorie, Clock clock,
            @Value("${app.seguridad.duracion-token}") Duration duracion) {
        this.jwtEncoder = jwtEncoder;
        this.usuarioRepositorie = usuarioRepositorie;
        this.clock = clock;
        this.duracion = duracion;
    }

    // El token se puede leer, pero no cambiar: por eso solo lleva el id y no datos personales
    public Jwt generar(Usuario usuario) {
        Instant ahora = clock.instant();

        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getId().toString())
                .claim(VERSION, usuario.getVersionToken())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), datos));
    }

    /**
     * Se ejecuta en cada petición, cuando la firma y la fecha del token ya son válidas.
     * Busca al usuario en la base: si lo desactivaron o cambió su rol o su clave, se aplica de inmediato.
     */
    public AbstractAuthenticationToken autenticar(Jwt token) {

        Number version = token.getClaim(VERSION);

        Usuario usuario = usuarioRepositorie.findById(UUID.fromString(token.getSubject()))
                .filter(Usuario::isActivo)
                .filter(u -> version != null && version.intValue() == u.getVersionToken())
                .orElseThrow(() -> new InvalidBearerTokenException("El token ya no es valido"));

        UUID doctorId = usuario.getDoctor() == null ? null : usuario.getDoctor().getId();
        Sesion sesion = new Sesion(usuario.getId(), usuario.getRol(), doctorId);

        return UsernamePasswordAuthenticationToken.authenticated(sesion, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol())));
    }

}
