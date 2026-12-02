package com.mibodeguita.api.dto;

import jakarta.validation.constraints.*;

/** Registro de un cliente en la tienda en línea (crea su cuenta). */
public record RegistroClienteRequest(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}|\\d{11}", message = "Ingrese su DNI (8 dígitos) o RUC (11 dígitos)")
        String numeroDocumento,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String nombres,

        @Size(max = 120, message = "Máximo 120 caracteres")
        String apellidos,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9")
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String email,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres")
        String password) {
}
