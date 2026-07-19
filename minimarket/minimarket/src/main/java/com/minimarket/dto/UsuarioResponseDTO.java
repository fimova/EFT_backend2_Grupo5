package com.minimarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;

// DTO para la respuesta de información de un usuario, contiene los campos que se devolverán al cliente al solicitar información de un usuario 
// Incluyendo su ID, nombre de usuario y roles asociados
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Información de un usuario registrado en el sistema.")
public class UsuarioResponseDTO {

    @Schema(
            description = "Identificador del usuario",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Nombre de usuario",
            example = "juan.perez"
    )
    private String username;

    @Schema(
            description = "Roles asignados al usuario",
            example = "[\"ROLE_CLIENTE\"]"
    )
    private Set<String> roles;

}
