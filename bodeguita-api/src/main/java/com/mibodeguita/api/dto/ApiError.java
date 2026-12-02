package com.mibodeguita.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error que recibe el frontend. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> errores) {

    public static ApiError de(int estado, String error, String mensaje, String ruta) {
        return new ApiError(LocalDateTime.now(), estado, error, mensaje, ruta, null);
    }
}
