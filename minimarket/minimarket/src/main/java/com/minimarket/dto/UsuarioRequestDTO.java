package com.minimarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

// DTO para la solicitud de creación o actualización de un usuario, contiene los campos necesarios para crear o modificar un usuario en el sistema
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos requeridos para registrar o actualizar un usuario del sistema.")
public class UsuarioRequestDTO {

    @Schema(
            description = "Nombre de usuario utilizado para iniciar sesión",
            example = "juan.perez",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 50)
    @Pattern(
            regexp = "^[a-zA-Z0-9_]+$",
            message = "Solo letras, números y guión bajo"
    )
    private String username;

    @Schema(
            description = "Contraseña del usuario",
            example = "Password123",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100)
    private String password;

}
