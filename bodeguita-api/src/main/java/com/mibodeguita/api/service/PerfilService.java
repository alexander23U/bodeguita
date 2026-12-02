package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.CambioPasswordRequest;
import com.mibodeguita.api.dto.PerfilRequest;
import com.mibodeguita.api.dto.UsuarioResponse;

/** Operaciones que cada usuario hace sobre su propia cuenta. */
public interface PerfilService {
    UsuarioResponse obtener(String username);
    UsuarioResponse actualizar(String username, PerfilRequest request);
    void cambiarPassword(String username, CambioPasswordRequest request);
}
