package com.mibodeguita.api.dto;

import java.math.BigDecimal;

/** Proyección usada por la consulta JPQL "SELECT new ..." de productos más vendidos. */
public record ProductoVendidoResponse(
        Long productoId,
        String nombre,
        Long cantidadVendida,
        BigDecimal totalVendido) {
}
