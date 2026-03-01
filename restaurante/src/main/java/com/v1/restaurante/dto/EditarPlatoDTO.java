package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record EditarPlatoDTO(@NotBlank String nombre, @NotNull BigDecimal precio, @NotBlank String descripcion, boolean activo,
                             @NotBlank Long idCategoria) {
}
