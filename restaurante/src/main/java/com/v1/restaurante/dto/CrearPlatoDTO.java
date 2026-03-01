package com.v1.restaurante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CrearPlatoDTO(
        @NotBlank(message = "Nombre del plato no puede estar vacio.")
        String nombre,
        @Positive(message = "Precio no puede ser menor a 0.")
        BigDecimal precio,
        @NotBlank(message = "Descripcon del plato no puede estar vacio.")
        String descripcion,
        @NotBlank(message = "Nombre de la categorio del plato no puede estar vacio.")
        Long idCategoria) {}
