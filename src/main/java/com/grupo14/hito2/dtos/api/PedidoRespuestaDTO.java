package com.grupo14.hito2.dtos.api;

import com.grupo14.hito2.entities.Pedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PedidoRespuestaDTO(
        Long id,
        LocalDate fecha,
        Long unidadId,
        String unidad,
        String festival,
        List<ItemPedidoRespuestaDTO> items,
        BigDecimal total) {

    public static PedidoRespuestaDTO desde(Pedido pedido) {
        return new PedidoRespuestaDTO(
                pedido.getId(),
                pedido.getFechaPedido(),
                pedido.getUnidadVenta().getId(),
                pedido.getUnidadVenta().getNombreComercial(),
                pedido.getFestival().getNombre(),
                pedido.getDetallesPedido().stream()
                        .map(ItemPedidoRespuestaDTO::desde)
                        .toList(),
                pedido.getTotal());
    }
}
