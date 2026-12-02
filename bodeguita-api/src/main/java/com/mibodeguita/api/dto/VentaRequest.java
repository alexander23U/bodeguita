package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.TipoComprobante;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VentaRequest(
        @NotNull(message = "El tipo de comprobante es obligatorio (BOLETA, FACTURA o TICKET)")
        TipoComprobante tipoComprobante,

        /** Opcional: ventas rápidas sin cliente. */
        Long clienteId,

        @NotEmpty(message = "La venta debe tener al menos un producto")
        List<@Valid ItemVentaRequest> items) {
}
