package com.minimarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos requeridos para agregar o actualizar un producto en el carrito de compras.")
public class CarritoRequestDTO {

    @Schema(
            description = "Identificador del usuario propietario del carrito",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "El usuario es obligatorio")
    private Long usuarioId;

    @Schema(
            description = "Identificador del producto que se agregará al carrito",
            example = "5",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "El producto es obligatorio")
    private Long productoId;

    @Schema(
            description = "Cantidad del producto que se desea agregar al carrito",
            example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "La cantidad es obligatoria")
    @Min(
        value = 1,
        message = "La cantidad debe ser mayor a cero"
    )
    private Integer cantidad;
}
