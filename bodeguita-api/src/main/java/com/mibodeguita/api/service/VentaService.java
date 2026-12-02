package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.VentaRequest;
import com.mibodeguita.api.dto.VentaResponse;
import com.mibodeguita.api.entity.Pedido;
import com.mibodeguita.api.entity.Venta;

import java.time.LocalDate;
import java.util.List;

public interface VentaService {
    List<VentaResponse> listar();
    List<VentaResponse> listarPorRangoDeFechas(LocalDate desde, LocalDate hasta);
    List<VentaResponse> listarPorCliente(Long clienteId);
    List<VentaResponse> listarPorVendedor(String username);
    VentaResponse obtener(Long id);
    VentaResponse registrar(VentaRequest request, String username);
    VentaResponse anular(Long id);
    Venta registrarDesdePedido(Pedido pedido, String username);
}
