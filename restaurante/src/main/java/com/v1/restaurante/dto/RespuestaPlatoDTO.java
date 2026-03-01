package com.v1.restaurante.dto;

import java.math.BigDecimal;

public record RespuestaPlatoDTO(String nombre, BigDecimal precio, String descripcion, String nombreCategoria, String urlImg) {}
