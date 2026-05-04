package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EditarVendedorDTO(
        @NotNull(message = "Es necesario indicar el nombre del vendedor.")
        @NotBlank(message = "El nombre del vendedor no puede estar vacío.")
        String nombre,
        @NotNull(message = "Es necesario indicar el estado del vendedor")
        @NotBlank(message = "El estado del vendedor no puede estar vacío.")
        String estado,
        @NotNull(message = "Es necesario indicar la contraseña del vendedor.")
        String password,
        @NotNull(message = "Es necesario indicar la confirmacion de la contraseña del vendedor.")
        String confirmPassword
) {
}
