package com.grupo14.hito2.repositories;

import com.grupo14.hito2.dtos.PlatoDTO;
import com.grupo14.hito2.entities.Plato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlatoRepository extends JpaRepository<Plato, Long> {

    // Todos los platos de una unidad (activos y dados de baja) para gestión
    @Query("SELECT p FROM Plato p WHERE p.unidadVenta.id = :unidadId")
    List<Plato> findByUnidadVentaId(@Param("unidadId") Long unidadId);

    // Activo o dado de baja: el nombre no se repite dentro de la unidad
    Optional<Plato> findFirstByUnidadVentaIdAndNombreIgnoreCase(Long unidadId, String nombre);

    // El plato con más unidades vendidas en un festival; si empatan, el primero por nombre.
    // Incluye los dados de baja: sus ventas ya ocurrieron
    @Query("""
        SELECT new com.grupo14.hito2.dtos.PlatoDTO(
            p.id,
            p.nombre,
            p.costoProduccion,
            p.precioVenta,
            CAST(SUM(dp.cantidad) AS int),
            SUM(dp.cantidad * dp.precioUnitario)
        )
        FROM DetallePedido dp
        JOIN dp.plato p
        WHERE p.unidadVenta.id = :unidadId
        AND dp.pedido.festival.id = :festivalId
        GROUP BY p.id, p.nombre, p.costoProduccion, p.precioVenta
        ORDER BY SUM(dp.cantidad) DESC, p.nombre
        LIMIT 1
        """)
    Optional<PlatoDTO> findPlatoEstrella(@Param("unidadId") long unidadId, @Param("festivalId") long festivalId);

    // Búsqueda de la API: cada filtro es opcional (null = no filtra). El nombre llega como patrón '%texto%' en minúscula
    @Query("""
        SELECT p FROM Plato p
        JOIN FETCH p.unidadVenta u
        WHERE (:unidadId IS NULL OR u.id = :unidadId)
        AND (:nombre IS NULL OR LOWER(p.nombre) LIKE :nombre)
        AND (:precioMin IS NULL OR p.precioVenta >= :precioMin)
        AND (:precioMax IS NULL OR p.precioVenta <= :precioMax)
        AND (:eliminado IS NULL OR p.eliminado = :eliminado)
        ORDER BY u.nombreComercial, p.nombre
        """)
    List<Plato> filtrar(@Param("unidadId") Long unidadId,
                        @Param("nombre") String nombre,
                        @Param("precioMin") BigDecimal precioMin,
                        @Param("precioMax") BigDecimal precioMax,
                        @Param("eliminado") Boolean eliminado);
}
