package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.CambioPasswordRequest;
import com.mibodeguita.api.dto.MensajeResponse;
import com.mibodeguita.api.dto.PerfilRequest;
import com.mibodeguita.api.dto.UsuarioResponse;
import com.mibodeguita.api.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * "Mi perfil": cada usuario (ADMIN o VENDEDOR) gestiona SU propia cuenta.
 * El usuario se toma del JWT (Authentication), nunca de la URL,
 * así nadie puede modificar el perfil de otra persona.
 */
@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public UsuarioResponse obtener(Authentication authentication) {
        return perfilService.obtener(authentication.getName());
    }

    @PutMapping
    public UsuarioResponse actualizar(@Valid @RequestBody PerfilRequest request, Authentication authentication) {
        return perfilService.actualizar(authentication.getName(), request);
    }

    @PutMapping("/password")
    public MensajeResponse cambiarPassword(@Valid @RequestBody CambioPasswordRequest request,
                                           Authentication authentication) {
        perfilService.cambiarPassword(authentication.getName(), request);
        return new MensajeResponse("Contraseña actualizada correctamente");
    }
}
