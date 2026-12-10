package com.grupo14.hito2.dtos;

import com.grupo14.hito2.entities.Empleado;
import com.grupo14.hito2.entities.Festival;
import com.grupo14.hito2.entities.UnidadVenta;

import java.time.LocalDate;

public record EmpleadoAltaRestDTO(
        Long id,
        String nombre,
        String apellido,
        Long dni,
        String email,
        LocalDate fechaIngreso,
        LocalDate fechaNacimiento,
        String tipoPersonal,
        boolean activo,
        Long unidadId,
        String unidadNombre,
        Long festivalId,
        String festivalNombre
) {
    public static EmpleadoAltaRestDTO de(Empleado empleado, UnidadVenta unidad) {
        Festival festival = unidad.getFestival();
        return new EmpleadoAltaRestDTO(
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getDni(),
                empleado.getEmail(),
                empleado.getFechaIngreso(),
                empleado.getFechaNacimiento(),
                empleado.getTipoPersonal().getValor(),
                empleado.isEstaActivo(),
                unidad.getId(),
                unidad.getNombreComercial(),
                festival != null ? festival.getId() : null,
                festival != null ? festival.getNombre() : null
        );
    }
}