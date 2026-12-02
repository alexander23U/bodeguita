package com.mibodeguita.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RestablecerPasswordRequest(
        @NotBlank(message = "Ingrese su correo")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @NotBlank(message = "Ingrese el código recibido")
        @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos")
        String codigo,

        @NotBlank(message = "Ingrese la nueva contraseña")
        @Size(min = 6, max = 60, message = "La nueva contraseña debe tener entre 6 y 60 caracteres")
        String passwordNueva) {
}
