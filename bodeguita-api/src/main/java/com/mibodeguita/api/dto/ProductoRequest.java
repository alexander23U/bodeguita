package com.mibodeguita.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "El código no debe superar 30 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres")
        String nombre,

        @Size(max = 255, message = "La descripción no debe superar 255 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.10", message = "El precio mínimo es S/ 0.10")
        @Digits(integer = 8, fraction = 2, message = "El precio admite como máximo 2 decimales")
        BigDecimal precio,

        @DecimalMin(value = "0.10", message = "El precio de oferta mínimo es S/ 0.10")
        @Digits(integer = 8, fraction = 2, message = "El precio de oferta admite como máximo 2 decimales")
        BigDecimal precioOferta,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @NotNull(message = "El stock mínimo es obligatorio")
        @Min(value = 0, message = "El stock mínimo no puede ser negativo")
        Integer stockMinimo,

        Boolean activo,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId) {
}
