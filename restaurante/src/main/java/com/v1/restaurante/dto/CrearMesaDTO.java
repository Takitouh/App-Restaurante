package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CrearMesaDTO(
        @NotNull(message = "Es necesario indicar el número de mesa para crear una mesa.") @NotEmpty
        String numMesa,
        boolean activo
) {
}
