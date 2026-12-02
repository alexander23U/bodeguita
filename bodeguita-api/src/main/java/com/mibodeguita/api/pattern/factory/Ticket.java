package com.mibodeguita.api.pattern.factory;

import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.entity.TipoComprobante;
import com.mibodeguita.api.exception.ReglaNegocioException;

import java.math.BigDecimal;

/** Ticket de caja: ventas rápidas de bajo monto, sin datos del cliente. */
public class Ticket implements Comprobante {

    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("100.00");

    @Override
    public TipoComprobante tipo() { return TipoComprobante.TICKET; }

    @Override
    public String serie() { return "T001"; }

    @Override
    public void validar(Cliente cliente, BigDecimal total) {
        if (total.compareTo(MONTO_MAXIMO) > 0) {
            throw new ReglaNegocioException("El ticket solo se emite para ventas de hasta S/ 100.00; emita una boleta");
        }
    }
}
