package com.grupo14.hito2.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Datos generales de la documentación OpenAPI que muestra Swagger UI (/swagger-ui.html).
 * Cada controller REST se agrupa con @Tag(name = ...) usando exactamente uno de estos nombres.
 */
@Configuration
public class OpenApiConfig {

    public static final String TAG_PEDIDOS = "Pedidos";
    public static final String TAG_PLATOS = "Platos";
    public static final String TAG_EMPLEADOS = "Empleados";

    @Bean
    OpenAPI epicentroGourmetOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Epicentro Gourmet - API REST")
                        .description("API del sistema de gestión de festivales gastronómicos (OO2 - UNLa, Grupo 14).")
                        .version("1.0"))
                .tags(List.of(
                        new Tag().name(TAG_PEDIDOS).description("Alta y consulta de pedidos de una unidad de venta"),
                        new Tag().name(TAG_PLATOS).description("Alta y consulta de platos de una unidad de venta"),
                        new Tag().name(TAG_EMPLEADOS).description("Alta y consulta del personal de una unidad de venta")));
    }
}