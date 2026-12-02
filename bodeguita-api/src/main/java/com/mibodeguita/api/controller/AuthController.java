package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.*;
import com.mibodeguita.api.service.AuthService;
import com.mibodeguita.api.service.RecuperacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RecuperacionService recuperacionService;

    public AuthController(AuthService authService, RecuperacionService recuperacionService) {
        this.authService = authService;
        this.recuperacionService = recuperacionService;
    }

    /** Público: devuelve el JWT si las credenciales son correctas. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Público: un cliente crea su cuenta en la tienda y queda con sesión iniciada. */
    @PostMapping("/registro")
    public ResponseEntity<LoginResponse> registro(@Valid @RequestBody RegistroClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarCliente(request));
    }

    /** Protegido: datos del usuario dueño del token. */
    @GetMapping("/me")
    public UsuarioResponse perfil(Authentication authentication) {
        return authService.perfil(authentication.getName());
    }

    /** Público: envía un código de 6 dígitos al correo registrado. */
    @PostMapping("/recuperar")
    public MensajeResponse recuperar(@Valid @RequestBody RecuperarPasswordRequest request) {
        recuperacionService.solicitarCodigo(request.email());
        return new MensajeResponse("Si el correo está registrado, recibirá un código de 6 dígitos válido por 15 minutos.");
    }

    /** Público: con el código correcto se asigna la nueva contraseña. */
    @PostMapping("/restablecer")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        recuperacionService.restablecer(request);
        return new MensajeResponse("Contraseña actualizada. Ya puede iniciar sesión.");
    }
}
