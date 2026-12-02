package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.UsuarioRequest;
import com.mibodeguita.api.dto.UsuarioResponse;
import com.mibodeguita.api.entity.Rol;
import com.mibodeguita.api.entity.Usuario;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.repository.VentaRepository;
import com.mibodeguita.api.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final VentaRepository ventaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, VentaRepository ventaRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.ventaRepository = ventaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        // Solo el personal de la bodega; las cuentas de clientes se ven en "Clientes"
        return usuarioRepository.findByRolNotOrderByUsernameAsc(Rol.CLIENTE).stream().map(UsuarioResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        validarRolPersonal(request.rol());
        if (request.password() == null || request.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario");
        }
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ReglaNegocioException("El usuario '" + request.username() + "' ya existe");
        }
        String email = normalizarEmail(request.email());
        if (email != null && usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("El correo " + email + " ya está registrado por otro usuario");
        }
        Usuario usuario = new Usuario(request.username(), passwordEncoder.encode(request.password()),
                request.nombreCompleto().trim(), request.rol());
        usuario.setActivo(request.activo() == null || request.activo());
        usuario.setEmail(email);
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request, String usernameActual) {
        Usuario usuario = buscarEntidad(id);
        validarRolPersonal(request.rol());
        validarRolPersonal(usuario.getRol());
        if (!usuario.getUsername().equals(request.username()) && usuarioRepository.existsByUsername(request.username())) {
            throw new ReglaNegocioException("El usuario '" + request.username() + "' ya existe");
        }
        boolean esUnoMismo = usuario.getUsername().equals(usernameActual);
        if (esUnoMismo && (Boolean.FALSE.equals(request.activo()) || request.rol() != usuario.getRol())) {
            throw new ReglaNegocioException("No puede desactivarse ni cambiarse el rol a sí mismo");
        }
        String email = normalizarEmail(request.email());
        if (email != null && usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ReglaNegocioException("El correo " + email + " ya está registrado por otro usuario");
        }
        usuario.setUsername(request.username());
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setEmail(email);
        usuario.setRol(request.rol());
        if (request.activo() != null) usuario.setActivo(request.activo());
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void eliminar(Long id, String usernameActual) {
        Usuario usuario = buscarEntidad(id);
        if (usuario.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puede eliminar su propio usuario");
        }
        if (ventaRepository.existsByUsuarioId(id)) {
            throw new ReglaNegocioException("El usuario " + usuario.getUsername()
                    + " tiene ventas registradas; desactívelo en lugar de eliminarlo");
        }
        usuarioRepository.delete(usuario);
    }

    private void validarRolPersonal(Rol rol) {
        if (rol == Rol.CLIENTE) {
            throw new ReglaNegocioException("Las cuentas de clientes se crean desde la tienda en línea");
        }
    }

    private String normalizarEmail(String email) {
        return (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + id + " no existe"));
    }
}
