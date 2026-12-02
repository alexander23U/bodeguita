package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.ItemVentaRequest;
import com.mibodeguita.api.dto.VentaRequest;
import com.mibodeguita.api.dto.VentaResponse;
import com.mibodeguita.api.entity.*;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.pattern.factory.Comprobante;
import com.mibodeguita.api.pattern.factory.ComprobanteFactory;
import com.mibodeguita.api.repository.ClienteRepository;
import com.mibodeguita.api.repository.ProductoRepository;
import com.mibodeguita.api.repository.UsuarioRepository;
import com.mibodeguita.api.repository.VentaRepository;
import com.mibodeguita.api.service.VentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ComprobanteFactory comprobanteFactory;

    public VentaServiceImpl(VentaRepository ventaRepository, ProductoRepository productoRepository,
                            ClienteRepository clienteRepository, UsuarioRepository usuarioRepository,
                            ComprobanteFactory comprobanteFactory) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.comprobanteFactory = comprobanteFactory;
    }

    // ===================== CONSULTAS =====================

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listar() {
        return ventaRepository.findAllByOrderByFechaDesc().stream().map(VentaResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listarPorRangoDeFechas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return ventaRepository.buscarPorRangoDeFechas(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX))
                .stream().map(VentaResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listarPorCliente(Long clienteId) {
        return ventaRepository.buscarPorCliente(clienteId).stream().map(VentaResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listarPorVendedor(String username) {
        return ventaRepository.buscarPorVendedor(username).stream().map(VentaResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id) {
        return VentaResponse.desde(buscarEntidad(id));
    }

    // ===================== TRANSACCIONES =====================

    /**
     * Registra una venta como UNA SOLA TRANSACCIÓN ("todo o nada"):
     *   1. valida cada producto y descuenta su stock,
     *   2. calcula totales e IGV según el comprobante creado por la FACTORY,
     *   3. asigna el correlativo (serie-número) y guarda cabecera + detalles.
     * Si cualquier paso falla (p. ej. falta stock del 3.er producto), Spring
     * hace ROLLBACK y los descuentos de stock ya hechos se deshacen.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VentaResponse registrar(VentaRequest request, String username) {
        Usuario vendedor = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + username + " no existe"));

        Cliente cliente = null;
        if (request.clienteId() != null) {
            cliente = clienteRepository.findById(request.clienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente con id " + request.clienteId() + " no existe"));
        }

        // PATRÓN FACTORY: se obtiene el comprobante sin conocer la clase concreta
        Comprobante comprobante = comprobanteFactory.crear(request.tipoComprobante());

        Venta venta = new Venta();
        venta.setTipoComprobante(comprobante.tipo());
        venta.setCliente(cliente);
        venta.setUsuario(vendedor);

        Set<Long> productosVistos = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemVentaRequest item : request.items()) {
            if (!productosVistos.add(item.productoId())) {
                throw new ReglaNegocioException("El producto con id " + item.productoId()
                        + " está repetido en la venta; agrupe las cantidades en un solo ítem");
            }
            // Bloqueo pesimista: nadie más puede modificar este stock hasta terminar la transacción
            Producto producto = productoRepository.buscarParaActualizarStock(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + item.productoId() + " no existe"));

            if (!producto.getActivo()) {
                throw new ReglaNegocioException("El producto '" + producto.getNombre() + "' está desactivado");
            }
            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Stock insuficiente de '" + producto.getNombre()
                        + "': disponible " + producto.getStock() + ", solicitado " + item.cantidad());
            }

            producto.setStock(producto.getStock() - item.cantidad());   // se descuenta dentro de la transacción

            DetalleVenta detalle = new DetalleVenta(producto, item.cantidad(), producto.getPrecioFinal());
            venta.agregarDetalle(detalle);
            total = total.add(detalle.getSubtotal());
        }

        // Reglas propias del tipo de comprobante (boleta > S/ 700, factura con RUC, ticket <= S/ 100)
        comprobante.validar(cliente, total);

        venta.setTotal(total);
        venta.setSubtotal(comprobante.calcularSubtotal(total));
        venta.setIgv(comprobante.calcularIgv(total));
        venta.setSerie(comprobante.serie());
        venta.setNumero(ventaRepository.ultimoNumeroDeSerie(comprobante.serie()) + 1);

        return VentaResponse.desde(ventaRepository.save(venta));
    }

    /**
     * Anula una venta y DEVUELVE el stock de cada producto, todo en una transacción.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VentaResponse anular(Long id) {
        Venta venta = buscarEntidad(id);
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new ReglaNegocioException("La venta " + venta.getNumeroComprobante() + " ya se encuentra anulada");
        }
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = productoRepository.buscarParaActualizarStock(detalle.getProducto().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
        venta.setEstado(EstadoVenta.ANULADA);
        return VentaResponse.desde(venta);
    }

    /**
     * Emite el comprobante de un pedido web ENTREGADO.
     * NO descuenta stock: ya se reservó cuando el cliente hizo el pedido.
     * Boleta para DNI, factura si el cliente tiene RUC (PATRÓN FACTORY).
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Venta registrarDesdePedido(Pedido pedido, String username) {
        Usuario vendedor = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + username + " no existe"));
        Cliente cliente = pedido.getCliente();
        Comprobante comprobante = comprobanteFactory.crear(cliente.tieneRuc() ? TipoComprobante.FACTURA : TipoComprobante.BOLETA);

        Venta venta = new Venta();
        venta.setTipoComprobante(comprobante.tipo());
        venta.setCliente(cliente);
        venta.setUsuario(vendedor);
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido d : pedido.getDetalles()) {
            DetalleVenta detalle = new DetalleVenta(d.getProducto(), d.getCantidad(), d.getPrecioUnitario());
            venta.agregarDetalle(detalle);
            total = total.add(detalle.getSubtotal());
        }
        comprobante.validar(cliente, total);
        venta.setTotal(total);
        venta.setSubtotal(comprobante.calcularSubtotal(total));
        venta.setIgv(comprobante.calcularIgv(total));
        venta.setSerie(comprobante.serie());
        venta.setNumero(ventaRepository.ultimoNumeroDeSerie(comprobante.serie()) + 1);
        return ventaRepository.save(venta);
    }

    private Venta buscarEntidad(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta con id " + id + " no existe"));
    }
}
