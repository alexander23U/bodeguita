package com.mibodeguita.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecuperarPasswordRequest(
        @NotBlank(message = "Ingrese su correo")
        @Email(message = "El correo no tiene un formato válido")
        String email) {
}
