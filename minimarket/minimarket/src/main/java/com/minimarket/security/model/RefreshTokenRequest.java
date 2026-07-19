package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO para la solicitud de refresh token, contiene el token de refresh enviado por el cliente  
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos necesarios para solicitar la renovación de un token JWT.")
public class RefreshTokenRequest {

    // El token de refresh es obligatorio para esta operación
    @Schema(
            description = "Refresh token válido generado durante la autenticación",
            example = "eyJhbGciOiJIUzI1NiJ9...",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El refresh token es obligatorio")
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
