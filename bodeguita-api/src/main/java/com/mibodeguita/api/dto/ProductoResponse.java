package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Producto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal precioOferta,
        BigDecimal precioFinal,
        int descuento,
        Integer stock,
        Integer stockMinimo,
        boolean stockBajo,
        Boolean activo,
        Long categoriaId,
        String categoriaNombre,
        String imagenUrl) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.tieneOferta() ? p.getPrecioOferta() : null, p.getPrecioFinal(), p.getPorcentajeDescuento(),
                p.getStock(), p.getStockMinimo(), p.isStockBajo(), p.getActivo(),
                p.getCategoria().getId(), p.getCategoria().getNombre(),
                p.getImagen() != null ? "/uploads/productos/" + p.getImagen() : null);
    }
}
