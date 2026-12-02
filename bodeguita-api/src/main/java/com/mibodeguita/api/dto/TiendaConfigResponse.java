package com.mibodeguita.api.dto;

import java.math.BigDecimal;

/** Datos públicos que necesita la tienda (envío, Yape, WhatsApp). */
public record TiendaConfigResponse(
        BigDecimal costoDelivery,
        BigDecimal deliveryGratisDesde,
        String yapeNumero,
        String yapeTitular,
        String whatsapp,
        String direccionTienda,
        String horario) {
}
