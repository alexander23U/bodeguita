package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.ClienteCuentaRequest;
import com.mibodeguita.api.dto.ClienteResponse;
import com.mibodeguita.api.service.ClienteCuentaService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** "Mi cuenta" del cliente (solo rol CLIENTE). */
@RestController
@RequestMapping("/api/mi-cuenta")
public class ClienteCuentaController {

    private final ClienteCuentaService servicio;

    public ClienteCuentaController(ClienteCuentaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ClienteResponse obtener(Authentication auth) {
        return servicio.obtener(auth.getName());
    }

    @PutMapping
    public ClienteResponse actualizar(@Valid @RequestBody ClienteCuentaRequest request, Authentication auth) {
        return servicio.actualizar(auth.getName(), request);
    }
}
