package com.grupo14.hito2.dtos.api;

import com.grupo14.hito2.entities.Plato;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/** Un plato tal como lo devuelve la API: sin las relaciones de la entidad (pedidos, unidad completa). */
@Schema(description = "Plato de una unidad de venta")
public record PlatoRespuestaDTO(
        @Schema(example = "9") Long id,
        @Schema(example = "Choripán Especial") String nombre,
        @Schema(description = "Costo de producción", example = "2500.00") BigDecimal costoProduccion,
        @Schema(description = "Precio de venta", example = "8000.00") BigDecimal precioVenta,
        @Schema(description = "true si el plato fue dado de baja (baja lógica)", example = "false") boolean eliminado,
        @Schema(description = "Id de la unidad de venta que lo ofrece", example = "3") Long unidadId,
        @Schema(description = "Nombre comercial de la unidad", example = "Food Truck La Primavera") String unidad) {

    public static PlatoRespuestaDTO desde(Plato plato) {
        return new PlatoRespuestaDTO(
                plato.getId(),
                plato.getNombre(),
                plato.getCostoProduccion(),
                plato.getPrecioVenta(),
                plato.isEliminado(),
                plato.getUnidadVenta().getId(),
                plato.getUnidadVenta().getNombreComercial());
    }
}
