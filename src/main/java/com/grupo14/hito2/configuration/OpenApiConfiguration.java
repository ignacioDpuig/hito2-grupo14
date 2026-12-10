package com.grupo14.hito2.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI hito2OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hito2 - API Festival Gastronómico")
                        .version("v1")
                        .description("Documentación de endpoints REST"));
    }
}