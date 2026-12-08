package com.grupo14.hito2.configuration;

import com.grupo14.hito2.dtos.api.ErrorApiDTO;
import com.grupo14.hito2.exceptions.NoEncontradoException;
import com.grupo14.hito2.exceptions.ReglaDeNegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Errores de la API REST: los convierte en un ErrorApiDTO (JSON) con el código HTTP que corresponde.
 * Solo aplica a los controllers de controllers.api; las vistas siguen usando ErrorHandler (página de error).
 * Va primero (HIGHEST_PRECEDENCE) para que ErrorHandler, que aplica a todos los controllers, no conteste con HTML.
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.grupo14.hito2.controllers.api")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    // Se pidió algo que no existe (unidad, plato...)
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorApiDTO> manejarNoEncontrado(NoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // Se rompió una regla del negocio: el mensaje ya está escrito para el usuario
    @ExceptionHandler(ReglaDeNegocioException.class)
    public ResponseEntity<ErrorApiDTO> manejarReglaDeNegocio(ReglaDeNegocioException e) {
        log.warn("API: operación rechazada: {}", e.getMessage());
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // Falló @Valid en el body: un mensaje por campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApiDTO> manejarBodyInvalido(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        // Validaciones de toda la clase (ej. @IngresoMayorDeEdad en CrearEmpleadoDTO): no son de un campo puntual
        e.getBindingResult().getGlobalErrors()
                .forEach(error -> errores.putIfAbsent("general", error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(ErrorApiDTO.deValidacion(errores));
    }

    // Falló una validación puesta directamente en un @RequestParam o @PathVariable (ej. @Positive long unidadId)
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorApiDTO> manejarParametroInvalido(HandlerMethodValidationException e) {
        String mensaje = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    // Un parámetro no se pudo convertir a su tipo (ej. fechaDesde=hola, unidadId=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorApiDTO> manejarTipoInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST,
                "El parámetro '" + e.getName() + "' tiene un valor inválido: '" + e.getValue() + "'");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorApiDTO> manejarParametroFaltante(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parámetro obligatorio '" + e.getParameterName() + "'");
    }

    // El body no es un JSON válido o un valor no tiene el formato esperado (ej. una fecha mal escrita)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorApiDTO> manejarJsonInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es un JSON válido o tiene un valor con formato incorrecto");
    }

    // Cualquier otro error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApiDTO> manejarInesperado(Exception e) {
        // Las excepciones de Spring MVC ya traen su código (405 método no permitido, 415 tipo de contenido...): se respeta
        if (e instanceof ErrorResponse errorDeSpring) {
            HttpStatus status = HttpStatus.valueOf(errorDeSpring.getStatusCode().value());
            return responder(status, errorDeSpring.getBody().getDetail());
        }
        // Un error del programa: el detalle va al log, nunca al cliente
        log.error("API: error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
    }

    private ResponseEntity<ErrorApiDTO> responder(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(ErrorApiDTO.de(status, mensaje));
    }
}