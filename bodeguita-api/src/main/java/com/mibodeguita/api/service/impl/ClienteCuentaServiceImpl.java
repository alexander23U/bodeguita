package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.ClienteCuentaRequest;
import com.mibodeguita.api.dto.ClienteResponse;
import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.repository.ClienteRepository;
import com.mibodeguita.api.service.ClienteCuentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteCuentaServiceImpl implements ClienteCuentaService {

    private final ClienteRepository clienteRepository;

    public ClienteCuentaServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(String username) {
        return ClienteResponse.desde(buscar(username));
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(String username, ClienteCuentaRequest r) {
        Cliente cliente = buscar(username);
        cliente.setNombres(r.nombres().trim());
        cliente.setApellidos(r.apellidos() == null || r.apellidos().isBlank() ? null : r.apellidos().trim());
        cliente.setTelefono(r.telefono());
        cliente.setDireccion(r.direccion() == null || r.direccion().isBlank() ? null : r.direccion().trim());
        cliente.getUsuario().setNombreCompleto(cliente.getNombreCompleto()); // mantiene el nombre de la cuenta
        return ClienteResponse.desde(cliente);
    }

    private Cliente buscar(String username) {
        return clienteRepository.findByUsuario_Username(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
    }
}
