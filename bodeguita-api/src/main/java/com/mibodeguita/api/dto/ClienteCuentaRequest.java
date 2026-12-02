package com.mibodeguita.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que el cliente puede actualizar desde "Mi cuenta". */
public record ClienteCuentaRequest(
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String nombres,

        @Size(max = 120, message = "Máximo 120 caracteres")
        String apellidos,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9")
        String telefono,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion) {
}
