package com.v1.restaurante.dto;

import com.v1.restaurante.entity.DetalleVenta;

import java.math.BigDecimal;
import java.util.List;

public record CalcularTotalVentaConDetalleVentaDTO(List<DetalleVenta> detalleVentas, BigDecimal total,
                                                   BigDecimal subTotal) {
}
