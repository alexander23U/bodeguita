package com.mibodeguita.api.security;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

/** Escribe errores de seguridad con el mismo formato JSON que GlobalExceptionHandler. */
final class RespuestaJson {

    private RespuestaJson() { }

    static void escribir(HttpServletResponse response, int estado, String error, String mensaje, String ruta)
            throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"fecha\":\"" + LocalDateTime.now() + "\","
                + "\"estado\":" + estado + ","
                + "\"error\":\"" + escapar(error) + "\","
                + "\"mensaje\":\"" + escapar(mensaje) + "\","
                + "\"ruta\":\"" + escapar(ruta) + "\"}");
    }

    private static String escapar(String texto) {
        return texto == null ? "" : texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
