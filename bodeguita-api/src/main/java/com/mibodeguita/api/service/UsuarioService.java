package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.UsuarioRequest;
import com.mibodeguita.api.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {
    List<UsuarioResponse> listar();
    UsuarioResponse obtener(Long id);
    UsuarioResponse crear(UsuarioRequest request);
    UsuarioResponse actualizar(Long id, UsuarioRequest request, String usernameActual);
    void eliminar(Long id, String usernameActual);
}
