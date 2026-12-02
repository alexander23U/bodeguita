package com.mibodeguita.api.pattern.factory;

import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.entity.TipoComprobante;
import com.mibodeguita.api.exception.ReglaNegocioException;

import java.math.BigDecimal;

/** Boleta de venta: para consumidor final. Si supera S/ 700 debe identificarse al cliente. */
public class Boleta implements Comprobante {

    private static final BigDecimal MONTO_MAXIMO_SIN_CLIENTE = new BigDecimal("700.00");

    @Override
    public TipoComprobante tipo() { return TipoComprobante.BOLETA; }

    @Override
    public String serie() { return "B001"; }

    @Override
    public void validar(Cliente cliente, BigDecimal total) {
        if (cliente == null && total.compareTo(MONTO_MAXIMO_SIN_CLIENTE) > 0) {
            throw new ReglaNegocioException("Las boletas mayores a S/ 700.00 requieren identificar al cliente con su DNI");
        }
    }
}
