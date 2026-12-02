package com.mibodeguita.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envía correos con Gmail (SMTP).
 *  - Si en application.properties se configuró spring.mail.* y app.mail.habilitado=true,
 *    el correo se envía de verdad.
 *  - Si no, funciona en MODO DESARROLLO: el contenido se muestra en la consola de Eclipse.
 */
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean habilitado;
    private final String remitente;

    public CorreoService(ObjectProvider<JavaMailSender> mailSender,
                         @Value("${app.mail.habilitado:false}") boolean habilitado,
                         @Value("${spring.mail.username:no-reply@mibodeguita.pe}") String remitente) {
        this.mailSender = mailSender;
        this.habilitado = habilitado;
        this.remitente = remitente;
    }

    /** @return true si se envió por correo; false si se mostró en consola (modo desarrollo). */
    public boolean enviar(String para, String asunto, String texto) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!habilitado || sender == null) {
            log.warn("""

                    ================ CORREO (MODO DESARROLLO) ================
                    Para:   {}
                    Asunto: {}
                    {}
                    ==========================================================""", para, asunto, texto);
            return false;
        }
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(para);
        mensaje.setSubject(asunto);
        mensaje.setText(texto);
        sender.send(mensaje);
        log.info("Correo enviado a {}", para);
        return true;
    }
}
