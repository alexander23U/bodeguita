package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.ProductoVendidoResponse;
import com.mibodeguita.api.dto.ResumenResponse;
import com.mibodeguita.api.entity.EstadoPedido;
import com.mibodeguita.api.entity.EstadoVenta;
import com.mibodeguita.api.repository.ClienteRepository;
import com.mibodeguita.api.repository.DetalleVentaRepository;
import com.mibodeguita.api.repository.PedidoRepository;
import com.mibodeguita.api.repository.ProductoRepository;
import com.mibodeguita.api.repository.VentaRepository;
import com.mibodeguita.api.service.ReporteService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReporteServiceImpl implements ReporteService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final PedidoRepository pedidoRepository;

    public ReporteServiceImpl(VentaRepository ventaRepository, ProductoRepository productoRepository,
                              ClienteRepository clienteRepository, DetalleVentaRepository detalleVentaRepository,
                              PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.detalleVentaRepository = detalleVentaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenResponse resumenDelDia() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = LocalDate.now().atTime(LocalTime.MAX);
        BigDecimal total = ventaRepository.sumarTotalEntreFechas(EstadoVenta.REGISTRADA, inicio, fin);
        return new ResumenResponse(
                ventaRepository.contarEntreFechas(EstadoVenta.REGISTRADA, inicio, fin),
                total != null ? total : BigDecimal.ZERO,
                productoRepository.countByActivoTrue(),
                productoRepository.contarConStockBajo(),
                clienteRepository.count(),
                pedidoRepository.countByEstado(EstadoPedido.PENDIENTE));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoVendidoResponse> topProductos(int limite) {
        int tope = Math.max(1, Math.min(limite, 20));
        return detalleVentaRepository.topProductosVendidos(EstadoVenta.REGISTRADA, PageRequest.of(0, tope));
    }
}
