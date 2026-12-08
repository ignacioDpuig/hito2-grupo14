package com.grupo14.hito2.dtos.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrearPedidoApiDTO(
        @NotEmpty(message = "El pedido debe tener al menos un plato")
        List<@Valid ItemPedidoApiDTO> items) {
}
