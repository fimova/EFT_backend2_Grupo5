package com.minimarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Información de un registro del carrito de compras.")
public class CarritoResponseDTO {

    @Schema(
            description = "Identificador del registro del carrito",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Identificador del usuario",
            example = "1"
    )
    private Long usuarioId;

    @Schema(
            description = "Nombre de usuario propietario del carrito",
            example = "juan.perez"
    )
    private String username;

    @Schema(
            description = "Identificador del producto",
            example = "5"
    )
    private Long productoId;

    @Schema(
            description = "Nombre del producto agregado al carrito",
            example = "Arroz Tucapel"
    )
    private String nombreProducto;

    @Schema(
            description = "Cantidad del producto agregada al carrito",
            example = "2"
    )
    private Integer cantidad;
}
