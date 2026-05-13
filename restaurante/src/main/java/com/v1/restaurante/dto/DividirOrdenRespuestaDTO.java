package com.v1.restaurante.dto;

import java.math.BigDecimal;

public record DividirOrdenRespuestaDTO(
        Long idVentaOriginal,
        BigDecimal totalVentaOriginal,
        BigDecimal propinaOriginal,
        Long idNuevaVenta,
        BigDecimal totalNuevaVenta,
        BigDecimal propinaNuevaVenta
) {
}

