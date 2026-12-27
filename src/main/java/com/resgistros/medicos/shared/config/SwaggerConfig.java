package com.resgistros.medicos.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Registros Medicos - API")
                        .description("API para venta de pasajes fluviales, encomiendas y abordaje QR")
                        .version("v1.0"));

    }

}
