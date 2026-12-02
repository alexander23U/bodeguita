package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.LoginRequest;
import com.mibodeguita.api.dto.LoginResponse;
import com.mibodeguita.api.dto.RegistroClienteRequest;
import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.entity.Rol;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.mibodeguita.api.dto.UsuarioResponse;
import com.mibodeguita.api.entity.Usuario;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.security.JwtService;
import com.mibodeguita.api.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService,
                           UsuarioRepository usuarioRepository, ClienteRepository clienteRepository,
                           PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registro de clientes de la tienda en línea (TRANSACCIÓN):
     * crea la cuenta (rol CLIENTE) y la vincula a su ficha de cliente.
     * Si el DNI ya existía porque compró en caja, se reutiliza esa ficha.
     * Al terminar inicia sesión automáticamente (devuelve el JWT).
     */
    @Override
    @Transactional
    public LoginResponse registrarCliente(RegistroClienteRequest r) {
        String email = r.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("Ya existe una cuenta con el correo " + email + ". Inicie sesión o recupere su contraseña.");
        }
        Cliente cliente = clienteRepository.findByNumeroDocumento(r.numeroDocumento()).orElseGet(Cliente::new);
        if (cliente.getUsuario() != null) {
            throw new ReglaNegocioException("El documento " + r.numeroDocumento() + " ya tiene una cuenta registrada");
        }
        cliente.setNumeroDocumento(r.numeroDocumento());
        cliente.setNombres(r.nombres().trim());
        cliente.setApellidos(r.apellidos() == null || r.apellidos().isBlank() ? null : r.apellidos().trim());
        cliente.setTelefono(r.telefono());
        cliente.setEmail(email);
        cliente.setDireccion(r.direccion() == null || r.direccion().isBlank() ? null : r.direccion().trim());

        Usuario cuenta = new Usuario("cli" + r.numeroDocumento(), passwordEncoder.encode(r.password()),
                cliente.getNombreCompleto(), Rol.CLIENTE);
        cuenta.setEmail(email);
        usuarioRepository.save(cuenta);
        cliente.setUsuario(cuenta);
        clienteRepository.save(cliente);
        usuarioRepository.flush();

        return login(new LoginRequest(cuenta.getUsername(), r.password()));
    }

    /**
     * 1. Spring Security valida usuario + contraseña (BCrypt) contra MySQL.
     *    Si son incorrectos lanza BadCredentialsException (-> HTTP 401).
     * 2. Se genera el JWT con el rol y el nombre como claims.
     */
    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails userDetails = (UserDetails) autenticacion.getPrincipal();
        Usuario usuario = usuarioRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        String token = jwtService.generarToken(userDetails, Map.of(
                "rol", usuario.getRol().name(),
                "nombre", usuario.getNombreCompleto()));

        return new LoginResponse(token, "Bearer", jwtService.getExpiracionMs(),
                usuario.getUsername(), usuario.getNombreCompleto(), usuario.getRol().name());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String username) {
        return usuarioRepository.findByUsername(username)
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
