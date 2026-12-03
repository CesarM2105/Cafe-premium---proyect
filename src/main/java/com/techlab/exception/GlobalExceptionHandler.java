package com.techlab.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private Map<String, Object> crearRespuesta(HttpStatus status, String mensaje) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("fecha", LocalDateTime.now().toString());
        respuesta.put("status", status.value());
        respuesta.put("mensaje", mensaje);
        return respuesta;
    }

    // 404
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(RecursoNoEncontradoException e) {
        return new ResponseEntity<>(crearRespuesta(HttpStatus.NOT_FOUND, e.getMessage()), HttpStatus.NOT_FOUND);
    }

    // 400 - no hay stock
    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> manejarStock(StockInsuficienteException e) {
        return new ResponseEntity<>(crearRespuesta(HttpStatus.BAD_REQUEST, e.getMessage()), HttpStatus.BAD_REQUEST);
    }

    // 400 - falla alguna validacion (@NotBlank, @Positive, etc)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage()));

        Map<String, Object> respuesta = crearRespuesta(HttpStatus.BAD_REQUEST, "Datos invalidos: " + errores.values());
        respuesta.put("errores", errores);
        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }

    // 400 - JSON mal escrito o estado que no existe
    @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> manejarBadRequest(Exception e) {
        return new ResponseEntity<>(crearRespuesta(HttpStatus.BAD_REQUEST, "Solicitud incorrecta: " + e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }

    // 400 - por ejemplo borrar algo que esta usado en otra tabla
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarIntegridad(DataIntegrityViolationException e) {
        return new ResponseEntity<>(
                crearRespuesta(HttpStatus.BAD_REQUEST, "No se puede completar la operacion porque el dato esta en uso"),
                HttpStatus.BAD_REQUEST);
    }
}
