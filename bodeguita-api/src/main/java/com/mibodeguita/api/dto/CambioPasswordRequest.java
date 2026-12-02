package com.mibodeguita.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordRequest(
        @NotBlank(message = "Ingrese su contraseña actual")
        String passwordActual,

        @NotBlank(message = "Ingrese la nueva contraseña")
        @Size(min = 6, max = 60, message = "La nueva contraseña debe tener entre 6 y 60 caracteres")
        String passwordNueva,

        @NotBlank(message = "Confirme la nueva contraseña")
        String confirmacion) {
}
