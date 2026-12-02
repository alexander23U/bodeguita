package com.mibodeguita.api.pattern.factory;

import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.entity.TipoComprobante;
import com.mibodeguita.api.exception.ReglaNegocioException;

import java.math.BigDecimal;

/** Factura: solo para clientes con RUC (empresas o negocios). */
public class Factura implements Comprobante {

    @Override
    public TipoComprobante tipo() { return TipoComprobante.FACTURA; }

    @Override
    public String serie() { return "F001"; }

    @Override
    public void validar(Cliente cliente, BigDecimal total) {
        if (cliente == null || !cliente.tieneRuc()) {
            throw new ReglaNegocioException("La factura requiere un cliente con RUC (11 dígitos)");
        }
    }
}
