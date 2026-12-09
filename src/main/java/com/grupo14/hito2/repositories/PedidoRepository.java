package com.grupo14.hito2.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.grupo14.hito2.entities.Pedido;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("""
            SELECT DISTINCT p FROM Pedido p
            LEFT JOIN FETCH p.detallesPedido detalle
            LEFT JOIN FETCH detalle.plato
            WHERE p.unidadVenta.id = :unidadId
            ORDER BY p.fechaPedido DESC, p.id DESC
            """)
    List<Pedido> findByUnidadVentaIdWithDetalles(@Param("unidadId") long unidadId);

    @Query("""
            SELECT DISTINCT p FROM Pedido p
            LEFT JOIN FETCH p.detallesPedido detalle
            LEFT JOIN FETCH detalle.plato
            WHERE (:unidadId IS NULL OR p.unidadVenta.id = :unidadId)
              AND (:fechaDesde IS NULL OR p.fechaPedido >= :fechaDesde)
              AND (:fechaHasta IS NULL OR p.fechaPedido <= :fechaHasta)
              AND (:platoId IS NULL OR EXISTS (
                    SELECT 1 FROM DetallePedido d2 WHERE d2.pedido = p AND d2.plato.id = :platoId))
            ORDER BY p.fechaPedido DESC, p.id DESC
            """)
    List<Pedido> filtrar(
            @Param("unidadId") Long unidadId,
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta,
            @Param("platoId") Long platoId);
}
