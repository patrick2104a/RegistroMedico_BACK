package com.resgistros.medicos.shared.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // Reloj con la hora de la clínica, aunque el servidor esté en otra zona horaria
    @Bean
    public Clock clock(@Value("${app.zona-horaria}") ZoneId zona) {
        return Clock.system(zona);
    }

}
