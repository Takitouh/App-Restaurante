package com.v1.restaurante.dto;

import com.v1.restaurante.entity.Venta;

import java.math.BigDecimal;

public record OrdenVentaDTO(BigDecimal total, Venta.VentaEstado estado) {
}
