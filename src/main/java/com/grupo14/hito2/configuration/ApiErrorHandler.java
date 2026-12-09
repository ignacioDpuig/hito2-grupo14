package com.grupo14.hito2.configuration;

import com.grupo14.hito2.controllers.api.EmpleadoRestController;
import com.grupo14.hito2.dtos.ApiErrorDTO;
import com.grupo14.hito2.exceptions.NoEncontradoException;
import com.grupo14.hito2.exceptions.ReglaDeNegocioException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = EmpleadoRestController.class)
public class ApiErrorHandler {

    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ApiErrorDTO> manejarNoEncontrado(NoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorDTO(e.getMessage()));
    }

    @ExceptionHandler(ReglaDeNegocioException.class)
    public ResponseEntity<ApiErrorDTO> manejarReglaDeNegocio(ReglaDeNegocioException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorDTO(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> manejarValidacion(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String mensaje = fieldError == null ? "Solicitud inválida" : fieldError.getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorDTO(mensaje));
    }
}
