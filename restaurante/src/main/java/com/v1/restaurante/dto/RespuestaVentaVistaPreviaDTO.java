package com.v1.restaurante.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

public record RespuestaVentaVistaPreviaDTO(
        BigDecimal total,
        Timestamp creadoEn
) {
}

