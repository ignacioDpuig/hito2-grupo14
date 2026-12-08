package com.grupo14.hito2.dtos.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoApiDTO(
        @NotNull(message = "El plato es obligatorio")
        Long platoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer cantidad) {
}
