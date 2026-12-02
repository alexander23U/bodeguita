package com.mibodeguita.api.dto;

import java.math.BigDecimal;

/** Indicadores del panel principal (dashboard). */
public record ResumenResponse(
        long ventasHoy,
        BigDecimal totalVendidoHoy,
        long productosActivos,
        long productosStockBajo,
        long clientes,
        long pedidosPendientes) {
}
