package com.minimarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos requeridos para registrar o actualizar un producto.")
public class ProductoRequestDTO {

    @Schema(
            description = "Nombre del producto",
            example = "Arroz Tucapel",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(
        message = "El nombre es obligatorio"
    )
    @Size(
        min = 2,
        max = 100,
        message = "El nombre debe tener entre 2 y 100 caracteres"
    )
    private String nombre;

    @Schema(
            description = "Precio unitario del producto",
            example = "1590",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "El precio es obligatorio"
    )
    @Min(
        value = 0,
        message = "El precio no puede ser negativo"
    )
    private Double precio;

    @Schema(
            description = "Cantidad disponible en inventario",
            example = "25",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "El stock es obligatorio"
    )
    @Min(
        value = 0,
        message = "El stock no puede ser negativo"
    )
    private Integer stock;

    @Schema(
            description = "Identificador de la categoría del producto",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "La categoría es obligatoria"
    )
    private Long categoriaId;
}
