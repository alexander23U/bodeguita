package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
        Long id,
        String comprobante,
        String tipoComprobante,
        LocalDateTime fecha,
        Long clienteId,
        String clienteDocumento,
        String clienteNombre,
        String vendedor,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total,
        String estado,
        List<DetalleVentaResponse> detalles) {

    public static VentaResponse desde(Venta v) {
        return new VentaResponse(
                v.getId(),
                v.getNumeroComprobante(),
                v.getTipoComprobante().name(),
                v.getFecha(),
                v.getCliente() != null ? v.getCliente().getId() : null,
                v.getCliente() != null ? v.getCliente().getNumeroDocumento() : null,
                v.getCliente() != null ? v.getCliente().getNombreCompleto() : "Cliente varios",
                v.getUsuario().getNombreCompleto(),
                v.getSubtotal(),
                v.getIgv(),
                v.getTotal(),
                v.getEstado().name(),
                v.getDetalles().stream().map(DetalleVentaResponse::desde).toList());
    }
}
