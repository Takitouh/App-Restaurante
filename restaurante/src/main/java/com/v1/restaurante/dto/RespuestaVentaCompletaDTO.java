package com.v1.restaurante.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public record RespuestaVentaCompletaDTO(
        Long id,
        BigDecimal total,
        BigDecimal propina,
        Timestamp creadoEn,
        String numMesa,
        List<RespuestaDetalleVentaDTO> detalles
) {
}

