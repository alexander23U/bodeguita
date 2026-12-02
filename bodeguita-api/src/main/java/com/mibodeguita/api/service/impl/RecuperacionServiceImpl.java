package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.RestablecerPasswordRequest;
import com.mibodeguita.api.entity.Usuario;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.service.CorreoService;
import com.mibodeguita.api.service.RecuperacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Recuperación de contraseña por código enviado al correo:
 *  1. El usuario pide el código con su correo.
 *  2. Se genera un código aleatorio de 6 dígitos, se guarda CIFRADO (BCrypt) y vence en 15 minutos.
 *  3. Con el código correcto (máx. 5 intentos) se asigna la nueva contraseña.
 */
@Service
public class RecuperacionServiceImpl implements RecuperacionService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionServiceImpl.class);
    private static final int MINUTOS_VIGENCIA = 15;
    private static final int MAX_INTENTOS = 5;
    private static final String MENSAJE_INVALIDO = "El código es incorrecto o ya venció. Solicite uno nuevo.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final SecureRandom aleatorio = new SecureRandom();

    public RecuperacionServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                   CorreoService correoService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    @Override
    @Transactional
    public void solicitarCodigo(String email) {
        // Si el correo no existe NO se informa (evita que alguien averigüe qué correos están registrados)
        usuarioRepository.findByEmailIgnoreCase(email.trim()).filter(Usuario::getActivo).ifPresentOrElse(usuario -> {
            String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
            usuario.setCodigoRecuperacion(passwordEncoder.encode(codigo));
            usuario.setCodigoExpira(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
            usuario.setIntentosCodigo(0);

            correoService.enviar(usuario.getEmail(), "Mi Bodeguita - Código para recuperar su contraseña", """
                    Hola %s:

                    Su código para restablecer la contraseña de Mi Bodeguita es:

                            %s

                    El código vence en %d minutos. Si usted no lo solicitó, ignore este mensaje.

                    Mi Bodeguita - Cajamarca""".formatted(usuario.getNombreCompleto(), codigo, MINUTOS_VIGENCIA));
        }, () -> log.info("Solicitud de recuperación para un correo no registrado: {}", email));
    }

    @Override
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void restablecer(RestablecerPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ReglaNegocioException(MENSAJE_INVALIDO));

        if (usuario.getCodigoRecuperacion() == null || usuario.getCodigoExpira() == null
                || usuario.getCodigoExpira().isBefore(LocalDateTime.now())) {
            usuario.limpiarRecuperacion();
            throw new ReglaNegocioException(MENSAJE_INVALIDO);
        }
        if (!passwordEncoder.matches(request.codigo(), usuario.getCodigoRecuperacion())) {
            int intentos = (usuario.getIntentosCodigo() == null ? 0 : usuario.getIntentosCodigo()) + 1;
            if (intentos >= MAX_INTENTOS) {
                usuario.limpiarRecuperacion();
                throw new ReglaNegocioException("Demasiados intentos fallidos. Solicite un nuevo código.");
            }
            usuario.setIntentosCodigo(intentos);
            throw new ReglaNegocioException("Código incorrecto. Le quedan " + (MAX_INTENTOS - intentos) + " intento(s).");
        }

        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
        usuario.limpiarRecuperacion();
    }
}
