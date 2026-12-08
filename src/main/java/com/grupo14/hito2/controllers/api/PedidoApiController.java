package com.grupo14.hito2.controllers.api;

import com.grupo14.hito2.configuration.OpenApiConfig;
import com.grupo14.hito2.dtos.api.CrearPedidoApiDTO;
import com.grupo14.hito2.dtos.api.ErrorApiDTO;
import com.grupo14.hito2.dtos.api.PedidoRespuestaDTO;
import com.grupo14.hito2.services.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = OpenApiConfig.TAG_PEDIDOS)
public class PedidoApiController {

    private final PedidoService pedidoService;

    @PostMapping("/api/unidades/{unidadId}/pedidos")
    @Operation(
            summary = "Crear un pedido",
            description = "Crea un pedido para la unidad con una lista de platos y cantidades.")
    @ApiResponse(responseCode = "201", description = "Pedido creado",
            content = @Content(schema = @Schema(implementation = PedidoRespuestaDTO.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @ApiResponse(responseCode = "404", description = "Unidad o plato inexistente",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    public ResponseEntity<PedidoRespuestaDTO> crear(
            @Parameter(description = "Identificador de la unidad de venta", example = "3")
            @PathVariable long unidadId,
            @Valid @RequestBody CrearPedidoApiDTO dto) {
        PedidoRespuestaDTO creado = pedidoService.crearDesdeApi(unidadId, dto);
        URI ubicacion = URI.create("/api/pedidos/" + creado.id());
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @GetMapping("/api/pedidos")
    @Operation(
            summary = "Listar pedidos",
            description = "Filtra pedidos por unidad, rango de fechas y plato. Todos los filtros son opcionales.")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PedidoRespuestaDTO.class))))
    @ApiResponse(responseCode = "400", description = "Parámetros inválidos o rango de fechas invertido",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    public List<PedidoRespuestaDTO> listar(
            @Parameter(description = "Identificador de la unidad de venta", example = "3")
            @RequestParam(required = false) Long unidadId,
            @Parameter(description = "Fecha inicial inclusive (AAAA-MM-DD)", example = "2026-12-07")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @Parameter(description = "Fecha final inclusive (AAAA-MM-DD)", example = "2026-12-08")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @Parameter(description = "Identificador de un plato incluido en el pedido", example = "7")
            @RequestParam(required = false) Long platoId) {
        return pedidoService.filtrar(unidadId, fechaDesde, fechaHasta, platoId);
    }
}
