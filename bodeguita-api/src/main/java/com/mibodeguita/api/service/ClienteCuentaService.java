package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.ClienteCuentaRequest;
import com.mibodeguita.api.dto.ClienteResponse;

/** "Mi cuenta" del cliente de la tienda en línea. */
public interface ClienteCuentaService {
    ClienteResponse obtener(String username);
    ClienteResponse actualizar(String username, ClienteCuentaRequest request);
}
