package com.resgistros.medicos.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // La API siempre responde JSON, salvo los archivos. Sin esto, quien pide un PDF con
    // "Accept: application/pdf" no podría recibir el mensaje de error y vería un 500
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer negociacion) {
        negociacion.ignoreAcceptHeader(true).defaultContentType(MediaType.APPLICATION_JSON, MediaType.ALL);
    }

}
