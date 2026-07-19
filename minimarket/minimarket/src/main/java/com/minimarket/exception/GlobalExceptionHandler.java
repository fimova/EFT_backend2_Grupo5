package com.minimarket.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 401 – credenciales incorrectas (usuario no encontrado o password erróneo) */
    @ExceptionHandler({UsernameNotFoundException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleAuthenticationException(RuntimeException ex) {
        logger.warn("Intento de autenticación fallido: {}", ex.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("error", "Credenciales inválidas");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
                ErrorResponse.builder()
                        .status(HttpStatus.UNAUTHORIZED.value())
                        .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                        .message("Credenciales incorrectas")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    /** 401 – cuenta bloqueada */
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLockedException(LockedException ex) {
        logger.warn("Intento de acceso a cuenta bloqueada: {}", ex.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("error", "Cuenta bloqueada. Contacte al administrador.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
                ErrorResponse.builder()
                        .status(HttpStatus.UNAUTHORIZED.value())
                        .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                        .message("Credenciales incorrectas")
                        .timestamp(LocalDateTime.now())

                        .build()
        );
    }

    /** 403 – autenticado pero sin permisos para el recurso */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        logger.warn("Acceso denegado: {}", ex.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("error", "No tiene permisos para acceder a este recurso");
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(
                ErrorResponse.builder()
                        .status(HttpStatus.FORBIDDEN.value())
                        .error(HttpStatus.FORBIDDEN.getReasonPhrase())
                        .message("Credenciales incorrectas")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    /** 400 – errores de validación de campos (@Valid) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
                ErrorResponse.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                        .message("Los datos enviados no son válidos.")
                        .timestamp(LocalDateTime.now())
                        .details(errors)
                        .build()
        );
    }

    /** 500 – errores no anticipados */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {

        ex.printStackTrace(); // <-- temporal

        logger.error("Tipo de excepción: {}", ex.getClass().getName());
        logger.error("Mensaje: {}", ex.getMessage(), ex);

        //logger.error("Error interno del servidor", ex);
        //Map<String, String> error = new HashMap<>();
        //error.put("error", "Error interno del servidor");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
                ErrorResponse.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                        .message("Error interno del servidor")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}
