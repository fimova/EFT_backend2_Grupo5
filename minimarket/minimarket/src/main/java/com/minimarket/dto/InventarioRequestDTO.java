package com.minimarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos requeridos para registrar o actualizar un movimiento de inventario.")
public class InventarioRequestDTO {

    @Schema(
            description = "Identificador del producto asociado al movimiento",
            example = "5",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "El producto es obligatorio"
    )
    private Long productoId;

    @Schema(
            description = "Cantidad de unidades involucradas en el movimiento",
            example = "10",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "La cantidad es obligatoria"
    )
    @Min(
        value = 1,
        message = "La cantidad debe ser mayor a cero"
    )
    private Integer cantidad;

    @Schema(
            description = "Tipo de movimiento realizado sobre el inventario",
            example = "Entrada",
            allowableValues = {"Entrada", "Salida"},
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    @Pattern(
        regexp = "^(Entrada|Salida)$",
        message = "Tipo de movimiento inválido"
    )
    private String tipoMovimiento;

    @Schema(
            description = "Fecha en que se registra el movimiento",
            example = "2026-07-12",
            type = "string",
            format = "date",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(
        message = "La fecha es obligatoria"
    )
    private Date fechaMovimiento;

}