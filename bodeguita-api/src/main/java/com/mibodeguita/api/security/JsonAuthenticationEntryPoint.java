package com.mibodeguita.api.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** 401: la petición no trae un token válido. */
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object errorJwt = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_JWT);
        String mensaje = errorJwt != null ? errorJwt.toString()
                : "Debe iniciar sesión para acceder a este recurso";
        RespuestaJson.escribir(response, 401, "Unauthorized", mensaje, request.getRequestURI());
    }
}
