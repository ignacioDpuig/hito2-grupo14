package com.grupo14.hito2.dtos.api;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de los errores de la API REST: los tres controllers responden igual cuando algo falla.
 * Lo arma ApiExceptionHandler; los controllers nunca lo construyen a mano.
 */
@Schema(description = "Error devuelto por la API REST")
public record ErrorApiDTO(
        @Schema(description = "Código HTTP", example = "400")
        int status,
        @Schema(description = "Qué salió mal, para mostrarle al usuario", example = "Hay datos inválidos en la solicitud")
        String mensaje,
        @Schema(description = "Error de cada campo inválido (vacío si el error no es de validación)",
                example = "{\"precioVenta\": \"El precio de venta debe ser mayor a 0\"}")
        Map<String, String> errores,
        @Schema(description = "Momento del error")
        LocalDateTime timestamp) {

    public static ErrorApiDTO de(HttpStatus status, String mensaje) {
        return new ErrorApiDTO(status.value(), mensaje, Map.of(), LocalDateTime.now());
    }

    public static ErrorApiDTO deValidacion(Map<String, String> errores) {
        return new ErrorApiDTO(HttpStatus.BAD_REQUEST.value(), "Hay datos inválidos en la solicitud", errores, LocalDateTime.now());
    }
}