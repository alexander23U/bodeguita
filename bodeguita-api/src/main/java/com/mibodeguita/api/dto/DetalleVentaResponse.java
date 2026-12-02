package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.DetalleVenta;

import java.math.BigDecimal;

public record DetalleVentaResponse(
        Long productoId,
        String productoCodigo,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static DetalleVentaResponse desde(DetalleVenta d) {
        return new DetalleVentaResponse(d.getProducto().getId(), d.getProducto().getCodigo(),
                d.getProducto().getNombre(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }
}
