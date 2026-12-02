package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CambioEstadoPedidoRequest(
        @NotNull(message = "Indique el nuevo estado")
        EstadoPedido estado,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String motivo) {
}
