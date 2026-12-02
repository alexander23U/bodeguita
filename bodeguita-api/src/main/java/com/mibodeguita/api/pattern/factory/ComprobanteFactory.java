package com.mibodeguita.api.pattern.factory;

import com.mibodeguita.api.entity.TipoComprobante;
import org.springframework.stereotype.Component;

/**
 * PATRÓN FACTORY (Factory Method / Simple Factory).
 *
 * El servicio de ventas no sabe qué clase concreta usar: solo pide
 * "dame el comprobante de tipo X" y trabaja con la interfaz Comprobante.
 * Agregar un nuevo tipo (p. ej. NOTA_VENTA) solo requiere una clase nueva
 * y una línea aquí, sin modificar VentaServiceImpl (principio abierto/cerrado).
 *
 * Además es un bean SINGLETON de Spring: existe una sola instancia en la aplicación.
 */
@Component
public class ComprobanteFactory {

    public Comprobante crear(TipoComprobante tipo) {
        return switch (tipo) {
            case BOLETA -> new Boleta();
            case FACTURA -> new Factura();
            case TICKET -> new Ticket();
        };
    }
}
