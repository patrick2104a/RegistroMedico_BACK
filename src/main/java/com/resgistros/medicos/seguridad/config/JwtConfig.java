package com.resgistros.medicos.seguridad.config;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/** Con el mismo secreto se firman y se comprueban los tokens. Quien lo tenga puede entrar como cualquiera. */
@Configuration
public class JwtConfig {

    private static final int MINIMO_BYTES = 32;

    private final SecretKey secreto;

    public JwtConfig(@Value("${app.seguridad.jwt-secreto}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MINIMO_BYTES)
            throw new IllegalStateException("JWT_SECRET debe tener al menos " + MINIMO_BYTES + " caracteres");
        this.secreto = new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secreto));
    }

    @Bean
    public JwtDecoder jwtDecoder(Clock clock) {
        JwtTimestampValidator vencimiento = new JwtTimestampValidator(Duration.ZERO);
        vencimiento.setClock(clock);

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secreto).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(vencimiento);
        return decoder;
    }

}
