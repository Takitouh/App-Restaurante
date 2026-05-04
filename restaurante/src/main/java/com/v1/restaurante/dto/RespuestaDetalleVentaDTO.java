package com.v1.restaurante.dto;

import java.math.BigDecimal;

public record RespuestaDetalleVentaDTO(
        Long idDetalle,
        Long idPlato,
        String nombrePlato,
        int cantidad,
        BigDecimal subTotal) {
}
