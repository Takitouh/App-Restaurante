package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record EditarMesaDTO(
        @NotNull @NotEmpty
        String numMesa,
        boolean activo
) {
}
