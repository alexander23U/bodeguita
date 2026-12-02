package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.RestablecerPasswordRequest;

public interface RecuperacionService {
    /** Genera un código de 6 dígitos y lo envía al correo del usuario. */
    void solicitarCodigo(String email);

    /** Verifica el código y cambia la contraseña. */
    void restablecer(RestablecerPasswordRequest request);
}
