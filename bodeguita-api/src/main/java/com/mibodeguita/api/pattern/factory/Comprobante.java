package com.mibodeguita.api.pattern.factory;

import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.entity.TipoComprobante;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PATRÓN FACTORY – Producto abstracto.
 * Cada tipo de comprobante conoce su serie y sus propias reglas de emisión.
 */
public interface Comprobante {

    BigDecimal TASA_IGV = new BigDecimal("0.18");

    TipoComprobante tipo();

    /** Serie SUNAT: B001, F001, T001. */
    String serie();

    /** Valida las reglas propias del comprobante; lanza ReglaNegocioException si no se cumplen. */
    void validar(Cliente cliente, BigDecimal total);

    /** Los precios de la bodega incluyen IGV: base = total / 1.18. */
    default BigDecimal calcularSubtotal(BigDecimal total) {
        return total.divide(BigDecimal.ONE.add(TASA_IGV), 2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularIgv(BigDecimal total) {
        return total.subtract(calcularSubtotal(total));
    }
}
