package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.ClienteRequest;
import com.mibodeguita.api.dto.ClienteResponse;

import java.util.List;

public interface ClienteService {
    List<ClienteResponse> listar();
    List<ClienteResponse> buscar(String texto);
    ClienteResponse obtener(Long id);
    ClienteResponse obtenerPorDocumento(String numeroDocumento);
    ClienteResponse crear(ClienteRequest request);
    ClienteResponse actualizar(Long id, ClienteRequest request);
    void eliminar(Long id);
}
