package com.mibodeguita.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos que el propio usuario puede cambiar desde "Mi perfil". */
public record PerfilRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String nombreCompleto,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String email) {
}
