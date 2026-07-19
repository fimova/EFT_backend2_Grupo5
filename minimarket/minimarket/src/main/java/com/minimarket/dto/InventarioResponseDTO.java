package com.minimarket.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Información de un movimiento de inventario registrado en el sistema.")
public class InventarioResponseDTO {

    @Schema(
            description = "Identificador del movimiento de inventario",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Identificador del producto asociado al movimiento",
            example = "5"
    )
    private Long productoId;

    @Schema(
            description = "Nombre del producto asociado al movimiento",
            example = "Arroz Tucapel"
    )
    private String nombreProducto;

    @Schema(
            description = "Cantidad de unidades registradas en el movimiento",
            example = "10"
    )
    private Integer cantidad;

    @Schema(
            description = "Tipo de movimiento realizado",
            example = "Entrada"
    )
    private String tipoMovimiento;

    @Schema(
            description = "Fecha en que se registró el movimiento",
            example = "2026-07-12",
            type = "string",
            format = "date"
    )
    private Date fechaMovimiento;

}
