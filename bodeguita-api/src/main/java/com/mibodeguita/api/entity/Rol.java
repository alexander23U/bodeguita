package com.mibodeguita.api.entity;

/**
 * Roles del sistema:
 *  - ADMIN:    gestiona todo (catálogo, usuarios, anulaciones, reportes)
 *  - VENDEDOR: atiende en caja y despacha los pedidos web
 *  - CLIENTE:  compra en la tienda en línea
 */
public enum Rol {
    ADMIN,
    VENDEDOR,
    CLIENTE
}
