package com.mibodeguita.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no debe superar 60 caracteres")
        String nombre,

        @Size(max = 200, message = "La descripción no debe superar 200 caracteres")
        String descripcion,

        Boolean activo) {
}
