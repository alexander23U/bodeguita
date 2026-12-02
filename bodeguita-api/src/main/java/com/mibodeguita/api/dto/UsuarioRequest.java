package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "[a-z0-9._]{4,40}", message = "Usuario: 4 a 40 caracteres en minúscula, números, punto o guion bajo")
        String username,

        /** Obligatoria al crear; opcional al actualizar (si viene vacía no se cambia). */
        @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres")
        String password,

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String nombreCompleto,

        @NotNull(message = "El rol es obligatorio (ADMIN o VENDEDOR)")
        Rol rol,

        Boolean activo,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String email) {
}
