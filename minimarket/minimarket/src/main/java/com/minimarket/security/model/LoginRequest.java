package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO para la solicitud de login, contiene el username y la contraseña enviados por el cliente
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Credenciales necesarias para autenticar un usuario en el sistema.")
public class LoginRequest {

    @Schema(
            description = "Nombre de usuario registrado en el sistema",
            example = "juan.perez",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El username es obligatorio")
    @Size(max = 50, message = "Username demasiado largo")
    private String username;

    @Schema(
            description = "Contraseña asociada al usuario",
            example = "Password123",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 100, message = "Contraseña demasiado larga")
    private String password;


    public String getUsername() {
        return username != null ? username.trim() : null;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
