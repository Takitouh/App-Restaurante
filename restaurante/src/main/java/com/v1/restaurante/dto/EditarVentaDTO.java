package com.v1.restaurante.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record EditarVentaDTO(
        @NotNull(message = "Es necesario indicar el número de mesa para editar esta venta.")
        @NotBlank(message = "El numero de la mesa no puede estar vacio.")
        String numMesa,
        @NotNull(message = "Es necesario indicar una propina valida")
        @PositiveOrZero(message = "La propina no puede ser negativa.")
        BigDecimal propina,
        @NotEmpty(message = "La lista de detalles de la venta no puede estar vacía.")
        List<CrearDetalleVentaDTO> detallesVenta
) {
}

