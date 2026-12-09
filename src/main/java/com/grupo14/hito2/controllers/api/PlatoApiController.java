package com.grupo14.hito2.controllers.api;

import com.grupo14.hito2.configuration.OpenApiConfig;
import com.grupo14.hito2.dtos.CrearPlatoDTO;
import com.grupo14.hito2.dtos.api.ErrorApiDTO;
import com.grupo14.hito2.dtos.api.PlatoRespuestaDTO;
import com.grupo14.hito2.services.PlatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

/** API REST de platos: alta en una unidad de venta y búsqueda con filtros. Solo recibe, delega en PlatoService y responde. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = OpenApiConfig.TAG_PLATOS)
public class PlatoApiController {

    private final PlatoService platoService;

    @Operation(summary = "Crear un plato en una unidad de venta",
            description = "Da de alta un plato con nombre, costo de producción y precio de venta. "
                    + "El precio no puede ser menor al costo y el nombre no se puede repetir dentro de la unidad.")
    @ApiResponse(responseCode = "201", description = "Plato creado; el header Location indica su URL")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o nombre repetido en la unidad",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @ApiResponse(responseCode = "404", description = "No existe la unidad de venta",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @PostMapping("/unidades/{unidadId}/platos")
    public ResponseEntity<PlatoRespuestaDTO> crear(
            @Parameter(description = "Id de la unidad de venta", example = "3") @PathVariable long unidadId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = {
                    @ExampleObject(name = "Plato válido",
                            value = "{\"nombre\": \"Choripán Especial\", \"costoProduccion\": 2500, \"precioVenta\": 8000}"),
                    @ExampleObject(name = "Inválido: sin nombre y precio menor al costo",
                            value = "{\"nombre\": \"\", \"costoProduccion\": 5000, \"precioVenta\": 3000}"),
                    @ExampleObject(name = "Inválido: nombre repetido en la unidad",
                            value = "{\"nombre\": \"Empanada de Carne\", \"costoProduccion\": 800, \"precioVenta\": 2500}")
            }))
            @Valid @RequestBody CrearPlatoDTO dto) {
        PlatoRespuestaDTO creado = platoService.crearPlatoEnUnidad(unidadId, dto);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/platos/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Buscar platos",
            description = "Todos los filtros son opcionales y se combinan entre sí. Sin filtros devuelve todos los platos.")
    @ApiResponse(responseCode = "200", description = "Platos que cumplen los filtros (lista vacía si no hay ninguno)",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlatoRespuestaDTO.class))))
    @ApiResponse(responseCode = "400", description = "Filtro inválido (ej. precio mínimo mayor al máximo o negativo)",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @GetMapping("/platos")
    public List<PlatoRespuestaDTO> buscar(
            @Parameter(description = "Id de la unidad de venta", example = "3")
            @RequestParam(required = false) Long unidadId,
            @Parameter(description = "Parte del nombre, sin distinguir mayúsculas", example = "empanada")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Precio de venta mínimo", example = "2000")
            @RequestParam(required = false) @PositiveOrZero(message = "El precio mínimo no puede ser negativo") BigDecimal precioMin,
            @Parameter(description = "Precio de venta máximo", example = "10000")
            @RequestParam(required = false) @PositiveOrZero(message = "El precio máximo no puede ser negativo") BigDecimal precioMax,
            @Parameter(description = "true: solo dados de baja · false: solo activos · vacío: todos")
            @RequestParam(required = false) Boolean eliminado) {
        return platoService.buscarPlatos(unidadId, nombre, precioMin, precioMax, eliminado);
    }

    @Operation(summary = "Obtener un plato por id", description = "Es la URL que devuelve el header Location al crear un plato.")
    @ApiResponse(responseCode = "200", description = "El plato")
    @ApiResponse(responseCode = "400", description = "El id no es un número",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @ApiResponse(responseCode = "404", description = "No existe el plato",
            content = @Content(schema = @Schema(implementation = ErrorApiDTO.class)))
    @GetMapping("/platos/{id}")
    public PlatoRespuestaDTO obtener(@Parameter(description = "Id del plato", example = "1") @PathVariable long id) {
        return platoService.obtenerPlato(id);
    }
}
