package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.DetallePedido;

import java.math.BigDecimal;

public record DetallePedidoResponse(
        Long productoId,
        String productoNombre,
        String imagenUrl,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static DetallePedidoResponse desde(DetallePedido d) {
        String imagen = d.getProducto().getImagen();
        return new DetallePedidoResponse(d.getProducto().getId(), d.getProducto().getNombre(),
                imagen != null ? "/uploads/productos/" + imagen : null,
                d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }
}
