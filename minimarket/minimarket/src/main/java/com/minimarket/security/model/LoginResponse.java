package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO para la respuesta de login, contiene el token de acceso y opcionalmente el token de refresh si se implementa esa funcionalidad
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta generada luego de una autenticación exitosa.")
public class LoginResponse {

    @Schema(
            description = "Token JWT utilizado para acceder a endpoints protegidos",
            example = "eyJhbGciOiJIUzI1NiJ9..."
    )
    private String token;

    @Schema(
            description = "Token utilizado para renovar el acceso cuando el JWT expire",
            example = "eyJhbGciOiJIUzI1NiJ9..."
    )
    private String refreshToken;


    public LoginResponse(String token) {
        this.token = token;
    }
}
