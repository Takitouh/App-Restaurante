package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotBlank;

public record CrearCategoriaPlatoDTO(
        @NotBlank(message = "Nombre de la categoria no puede estar vacio.")
        String nombre,
        boolean activo) {
}
