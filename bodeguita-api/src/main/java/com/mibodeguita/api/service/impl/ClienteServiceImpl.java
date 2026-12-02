package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.ClienteRequest;
import com.mibodeguita.api.dto.ClienteResponse;
import com.mibodeguita.api.entity.Cliente;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.ClienteRepository;
import com.mibodeguita.api.repository.PedidoRepository;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.repository.VentaRepository;
import com.mibodeguita.api.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final VentaRepository ventaRepository;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository, VentaRepository ventaRepository,
                              PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.ventaRepository = ventaRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAllByOrderByNombresAsc().stream().map(ClienteResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscar(String texto) {
        return clienteRepository.buscarPorTexto(texto.trim()).stream().map(ClienteResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorDocumento(String numeroDocumento) {
        return clienteRepository.findByNumeroDocumento(numeroDocumento)
                .map(ClienteResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un cliente con documento " + numeroDocumento));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByNumeroDocumento(request.numeroDocumento())) {
            throw new ReglaNegocioException("Ya existe un cliente con el documento " + request.numeroDocumento());
        }
        Cliente cliente = new Cliente();
        copiarDatos(request, cliente);
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarEntidad(id);
        if (clienteRepository.existsByNumeroDocumentoAndIdNot(request.numeroDocumento(), id)) {
            throw new ReglaNegocioException("Ya existe otro cliente con el documento " + request.numeroDocumento());
        }
        copiarDatos(request, cliente);
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscarEntidad(id);
        if (ventaRepository.existsByClienteId(id)) {
            throw new ReglaNegocioException("No se puede eliminar a " + cliente.getNombreCompleto()
                    + " porque tiene ventas registradas");
        }
        if (pedidoRepository.existsByClienteId(id)) {
            throw new ReglaNegocioException("No se puede eliminar a " + cliente.getNombreCompleto()
                    + " porque tiene pedidos en la tienda en línea");
        }
        var cuenta = cliente.getUsuario();
        clienteRepository.delete(cliente);
        if (cuenta != null) usuarioRepository.delete(cuenta); // también se elimina su cuenta web
    }

    private void copiarDatos(ClienteRequest r, Cliente c) {
        c.setNumeroDocumento(r.numeroDocumento());
        c.setNombres(r.nombres().trim());
        c.setApellidos(vacioANull(r.apellidos()));
        c.setTelefono(vacioANull(r.telefono()));
        c.setEmail(vacioANull(r.email()));
        c.setDireccion(vacioANull(r.direccion()));
    }

    private String vacioANull(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private Cliente buscarEntidad(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente con id " + id + " no existe"));
    }
}
