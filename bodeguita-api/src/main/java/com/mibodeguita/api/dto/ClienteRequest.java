package com.mibodeguita.api.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(
        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "\\d{8}|\\d{11}", message = "Debe ser un DNI (8 dígitos) o RUC (11 dígitos)")
        String numeroDocumento,

        @NotBlank(message = "Los nombres o razón social son obligatorios")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String nombres,

        @Size(max = 120, message = "Máximo 120 caracteres")
        String apellidos,

        @Pattern(regexp = "^$|9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String email,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion) {
}
