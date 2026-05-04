package com.v1.restaurante.dto;

import java.math.BigDecimal;

public record PlatoMenuDTO(Long id, String nombre, BigDecimal precio, String descripcion, String urlImg) {
}
