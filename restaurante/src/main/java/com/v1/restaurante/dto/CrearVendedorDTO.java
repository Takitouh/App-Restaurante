package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearVendedorDTO(
        @NotBlank(message = "El nombre del vendedor no puede estar vacío.")
        @NotNull(message = "Es necesario indicar el nombre del vendedor.")
        String nombre,
        @NotBlank(message = "La contraseña del vendedor no puede estar vacía.")
        @NotNull(message = "Es necesario indicar la contraseña del vendedor.")
        String password,
        @NotBlank(message = "La confirmacion de la contraseña del vendedor no puede estar vacía.")
        @NotNull(message = "Es necesario indicar la confirmacion de la contraseña del vendedor.")
        String confirmPassword,
        @NotNull(message = "Es necesario indicar el estado del vendedor")
        @NotBlank(message = "El estado del vendedor no puede estar vacío.")
        String estado) {
}
