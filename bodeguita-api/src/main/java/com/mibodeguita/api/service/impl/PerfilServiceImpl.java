package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.CambioPasswordRequest;
import com.mibodeguita.api.dto.PerfilRequest;
import com.mibodeguita.api.dto.UsuarioResponse;
import com.mibodeguita.api.entity.Usuario;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.service.PerfilService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilServiceImpl implements PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(String username) {
        return UsuarioResponse.desde(buscar(username));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(String username, PerfilRequest request) {
        Usuario usuario = buscar(username);
        String email = (request.email() == null || request.email().isBlank()) ? null : request.email().trim().toLowerCase();
        if (email != null && usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, usuario.getId())) {
            throw new ReglaNegocioException("El correo " + email + " ya está registrado por otro usuario");
        }
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setEmail(email);
        return UsuarioResponse.desde(usuario);
    }

    @Override
    @Transactional
    public void cambiarPassword(String username, CambioPasswordRequest request) {
        Usuario usuario = buscar(username);
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        if (!request.passwordNueva().equals(request.confirmacion())) {
            throw new ReglaNegocioException("La confirmación no coincide con la nueva contraseña");
        }
        if (passwordEncoder.matches(request.passwordNueva(), usuario.getPassword())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la actual");
        }
        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
    }

    private Usuario buscar(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
