package com.grupo14.hito2.dtos.api;

import com.grupo14.hito2.entities.DetallePedido;

import java.math.BigDecimal;

public record ItemPedidoRespuestaDTO(
        Long platoId,
        String plato,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static ItemPedidoRespuestaDTO desde(DetallePedido detalle) {
        return new ItemPedidoRespuestaDTO(
                detalle.getPlato().getId(),
                detalle.getPlato().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal());
    }
}
