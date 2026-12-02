package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String codigo,
        LocalDateTime fecha,
        LocalDateTime fechaActualizacion,
        String estado,
        String tipoEntrega,
        String direccionEntrega,
        String referencia,
        String telefonoContacto,
        String metodoPago,
        String numeroOperacion,
        String notas,
        String motivoCancelacion,
        BigDecimal subtotal,
        BigDecimal costoEnvio,
        BigDecimal total,
        Long clienteId,
        String clienteNombre,
        String clienteDocumento,
        String comprobante,
        List<DetallePedidoResponse> detalles) {

    public static PedidoResponse desde(Pedido p) {
        return new PedidoResponse(p.getId(), p.getCodigo(), p.getFecha(), p.getFechaActualizacion(),
                p.getEstado().name(), p.getTipoEntrega().name(), p.getDireccionEntrega(), p.getReferencia(),
                p.getTelefonoContacto(), p.getMetodoPago().name(), p.getNumeroOperacion(), p.getNotas(),
                p.getMotivoCancelacion(), p.getSubtotal(), p.getCostoEnvio(), p.getTotal(),
                p.getCliente().getId(), p.getCliente().getNombreCompleto(), p.getCliente().getNumeroDocumento(),
                p.getVenta() != null ? p.getVenta().getNumeroComprobante() : null,
                p.getDetalles().stream().map(DetallePedidoResponse::desde).toList());
    }
}
