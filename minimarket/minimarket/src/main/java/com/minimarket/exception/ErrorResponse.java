package com.minimarket.exception;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta estándar para errores de la API")
public class ErrorResponse {

    @Schema(example = "400")
    private int status;

    @Schema(example = "Bad Request")
    private String error;

    @Schema(example = "Los datos enviados no son válidos")
    private String message;

    @Schema(example = "2026-07-17T00:39:04")
    private LocalDateTime timestamp;

    @Schema(example = "{\"username\":\"No puede estar vacío\"}")
    private Map<String, String> details;
}
