package com.grupo14.hito2.controllers.api;

import com.grupo14.hito2.configuration.OpenApiConfig;
import com.grupo14.hito2.dtos.CrearEmpleadoDTO;
import com.grupo14.hito2.dtos.EmpleadoAltaRestDTO;
import com.grupo14.hito2.dtos.EmpleadoRestDTO;
import com.grupo14.hito2.services.EmpleadoService;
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
    public ResponseEntity<EmpleadoAltaRestDTO> crearEmpleado(@Valid @RequestBody CrearEmpleadoDTO dto,
                                                             @RequestParam long unidadId) {
        EmpleadoAltaRestDTO creado = empleadoService.crearEmpleadoEnUnidad(unidadId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    public List<EmpleadoRestDTO> obtenerEmpleados(
            @RequestParam long festivalId,
            @RequestParam long unidadId,
            @RequestParam long dni
    ) {
        return empleadoService.obtenerEmpleadosParaApi(festivalId, unidadId, dni);
    }
}
