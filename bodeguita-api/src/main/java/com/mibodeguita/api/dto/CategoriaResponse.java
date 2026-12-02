package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Categoria;

public record CategoriaResponse(Long id, String nombre, String descripcion, Boolean activo) {

    public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.getActivo());
    }
}
