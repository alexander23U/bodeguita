package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.CambioEstadoPedidoRequest;
import com.mibodeguita.api.dto.PedidoRequest;
import com.mibodeguita.api.dto.PedidoResponse;
import com.mibodeguita.api.entity.EstadoPedido;

import java.util.List;

public interface PedidoService {
    // ----- Cliente -----
    PedidoResponse crear(String username, PedidoRequest request);
    List<PedidoResponse> misPedidos(String username);
    PedidoResponse cancelarPorCliente(Long id, String username);
    PedidoResponse obtener(Long id, String username, boolean esPersonal);
    // ----- Personal de la bodega -----
    List<PedidoResponse> listar(EstadoPedido estado);
    PedidoResponse cambiarEstado(Long id, CambioEstadoPedidoRequest request, String username);
}
