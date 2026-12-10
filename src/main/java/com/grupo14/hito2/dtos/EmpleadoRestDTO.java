package com.grupo14.hito2.dtos;

import com.grupo14.hito2.entities.Empleado;

import java.time.LocalDate;

public record EmpleadoRestDTO(
        Long id,
        String nombre,
        String apellido,
        Long dni,
        String email,
        LocalDate fechaIngreso,
        LocalDate fechaNacimiento,
        String tipoPersonal,
        boolean activo
) {
    public static EmpleadoRestDTO de(Empleado empleado) {
        return new EmpleadoRestDTO(
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getDni(),
                empleado.getEmail(),
                empleado.getFechaIngreso(),
                empleado.getFechaNacimiento(),
                empleado.getTipoPersonal().getValor(),
                empleado.isEstaActivo()
        );
    }
}
