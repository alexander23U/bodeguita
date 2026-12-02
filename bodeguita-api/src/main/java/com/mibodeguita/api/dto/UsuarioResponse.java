package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Usuario;

public record UsuarioResponse(Long id, String username, String nombreCompleto, String rol, Boolean activo, String email) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getRol().name(),
                u.getActivo(), u.getEmail());
    }
}
