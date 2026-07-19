package com.minimarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Información de un producto registrada en el sistema.")
public class ProductoResponseDTO {

    @Schema(
            description = "Identificador del producto",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Nombre del producto",
            example = "Arroz Tucapel"
    )
    private String nombre;

    @Schema(
            description = "Precio unitario",
            example = "1590"
    )
    private Double precio;

    @Schema(
            description = "Cantidad disponible en inventario",
            example = "25"
    )
    private Integer stock;

    @Schema(
            description = "Identificador de la categoría",
            example = "1"
    )
    private Long categoriaId;

    @Schema(
            description = "Nombre de la categoría",
            example = "Abarrotes"
    )
    private String nombreCategoria;
}
