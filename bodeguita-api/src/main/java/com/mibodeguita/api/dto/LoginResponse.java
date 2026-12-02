package com.mibodeguita.api.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnMs,
        String username,
        String nombreCompleto,
        String rol) {
}
