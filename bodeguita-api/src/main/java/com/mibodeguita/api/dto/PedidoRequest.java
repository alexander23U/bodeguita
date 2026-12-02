package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.MetodoPago;
import com.mibodeguita.api.entity.TipoEntrega;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record PedidoRequest(
        @NotNull(message = "Elija recojo en tienda o delivery")
        TipoEntrega tipoEntrega,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccionEntrega,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String referencia,

        @NotBlank(message = "El celular de contacto es obligatorio")
        @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9")
        String telefonoContacto,

        @NotNull(message = "Elija el método de pago")
        MetodoPago metodoPago,

        @Pattern(regexp = "^$|\\d{6,12}", message = "El N.° de operación tiene entre 6 y 12 dígitos")
        String numeroOperacion,

        @Size(max = 300, message = "Máximo 300 caracteres")
        String notas,

        @NotEmpty(message = "El carrito está vacío")
        List<@Valid ItemVentaRequest> items) {
}
