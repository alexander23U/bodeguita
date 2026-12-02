package com.mibodeguita.api.entity;

/** Ciclo de vida de un pedido web. */
public enum EstadoPedido {
    PENDIENTE,   // recién registrado por el cliente
    CONFIRMADO,  // la bodega lo aceptó (y verificó el Yape si corresponde)
    LISTO,       // listo para recoger o en camino (delivery)
    ENTREGADO,   // entregado: se emite la boleta/factura
    CANCELADO    // cancelado: se devuelve el stock
}
