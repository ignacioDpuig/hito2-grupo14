package com.grupo14.hito2.controllers.api;

import com.grupo14.hito2.configuration.OpenApiConfig;
import com.grupo14.hito2.dtos.CrearEmpleadoDTO;
import com.grupo14.hito2.dtos.EmpleadoAltaRestDTO;
import com.grupo14.hito2.dtos.EmpleadoRestDTO;
import com.grupo14.hito2.services.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/empleados")
@RequiredArgsConstructor
@Tag(name = OpenApiConfig.TAG_EMPLEADOS)
public class EmpleadoRestController {

    private final EmpleadoService empleadoService;

    @PostMapping
    @Operation(
            summary = "Crear empleado",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Crear empleado cajero",
                                    value = """
                                            {
                                              "nombre": "Lean",
                                              "apellido": "Gomez",
                                              "dni": 12312323,
                                              "email": "leandrokaul@hotmail.com",
                                              "tipoPersonal": "Cajero",
                                              "turno": "Noche",
                                              "fechaNacimiento": "1995-08-20",
                                              "fechaIngreso": "2026-12-01"
                                            }
                                            """
                            )
                    )
            )
    )
    public ResponseEntity<EmpleadoAltaRestDTO> crearEmpleado(@Valid @RequestBody CrearEmpleadoDTO dto,
                                                             @RequestParam long unidadId) {
        EmpleadoAltaRestDTO creado = empleadoService.crearEmpleadoEnUnidad(unidadId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @Operation(
            summary = "Obtener empleados por festival, unidad y DNI",
            description = "Devuelve los empleados que coinciden con el DNI dentro de una unidad de venta y festival específicos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Empleados encontrados",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = EmpleadoRestDTO.class)),
                            examples = @ExampleObject(
                                    name = "Respuesta OK",
                                    value = """
                                            [
                                              {
                                                "id": 2,
                                                "nombre": "Carlos",
                                                "apellido": "López",
                                                "dni": 87654321,
                                                "email": "carlos@email.com",
                                                "fechaIngreso": "2023-02-15",
                                                "fechaNacimiento": "1988-03-20",
                                                "tipoPersonal": "Cocinero",
                                                "activo": true
                                              }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Festival, unidad o personal no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            { "mensaje": "Personal no encontrado" }
                                            """
                            )
                    )
            )
    })
    public List<EmpleadoRestDTO> obtenerEmpleados(
            @Parameter(description = "ID del festival", example = "1")
            @RequestParam long festivalId,
            @Parameter(description = "ID de la unidad de venta", example = "1")
            @RequestParam(required = false) Long unidadId,
            @Parameter(description = "DNI del empleado", example = "87654321")
            @RequestParam(required = false) Long dni
    ) {
        return empleadoService.obtenerEmpleadosParaApi(festivalId, unidadId, dni);
    }
}
