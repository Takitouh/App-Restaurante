package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CrearDetalleVentaDTO(
        @NotNull(message = "Es necesario indicar el identificador del plato para crear el detalle de la venta.")
        Long idPlato,
        @Positive(message = "La cantidad debe ser un valor positivo.")
        int cantidad
) {
}
