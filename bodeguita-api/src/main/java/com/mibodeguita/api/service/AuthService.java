package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.LoginRequest;
import com.mibodeguita.api.dto.LoginResponse;
import com.mibodeguita.api.dto.RegistroClienteRequest;
import com.mibodeguita.api.dto.UsuarioResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    UsuarioResponse perfil(String username);
    LoginResponse registrarCliente(RegistroClienteRequest request);
}
