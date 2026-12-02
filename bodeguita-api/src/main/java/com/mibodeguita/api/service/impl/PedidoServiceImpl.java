package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.CambioEstadoPedidoRequest;
import com.mibodeguita.api.dto.ItemVentaRequest;
import com.mibodeguita.api.dto.PedidoRequest;
import com.mibodeguita.api.dto.PedidoResponse;
import com.mibodeguita.api.entity.*;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.ClienteRepository;
import com.mibodeguita.api.repository.PedidoRepository;
import com.mibodeguita.api.repository.ProductoRepository;
import com.mibodeguita.api.service.PedidoService;
import com.mibodeguita.api.service.VentaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Pedidos de la tienda en línea.
 *  - Crear: TRANSACCIÓN que reserva (descuenta) el stock de cada producto.
 *  - Cancelar: TRANSACCIÓN que devuelve el stock.
 *  - Entregar: TRANSACCIÓN que emite la boleta/factura (VentaService + Factory).
 */
@Service
public class PedidoServiceImpl implements PedidoService {

    /** Transiciones de estado permitidas (máquina de estados). */
    private static final Map<EstadoPedido, Set<EstadoPedido>> TRANSICIONES = Map.of(
            EstadoPedido.PENDIENTE, EnumSet.of(EstadoPedido.CONFIRMADO, EstadoPedido.CANCELADO),
            EstadoPedido.CONFIRMADO, EnumSet.of(EstadoPedido.LISTO, EstadoPedido.CANCELADO),
            EstadoPedido.LISTO, EnumSet.of(EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO),
            EstadoPedido.ENTREGADO, EnumSet.noneOf(EstadoPedido.class),
            EstadoPedido.CANCELADO, EnumSet.noneOf(EstadoPedido.class));

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final VentaService ventaService;
    private final BigDecimal costoDelivery;
    private final BigDecimal deliveryGratisDesde;

    public PedidoServiceImpl(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                             ClienteRepository clienteRepository, VentaService ventaService,
                             @Value("${app.tienda.costo-delivery:5.00}") BigDecimal costoDelivery,
                             @Value("${app.tienda.delivery-gratis-desde:80.00}") BigDecimal deliveryGratisDesde) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.ventaService = ventaService;
        this.costoDelivery = costoDelivery;
        this.deliveryGratisDesde = deliveryGratisDesde;
    }

    // ======================= CLIENTE =======================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PedidoResponse crear(String username, PedidoRequest r) {
        Cliente cliente = clientePorUsuario(username);

        if (r.tipoEntrega() == TipoEntrega.DELIVERY && (r.direccionEntrega() == null || r.direccionEntrega().isBlank())) {
            throw new ReglaNegocioException("Ingrese la dirección de entrega para el delivery");
        }
        if (r.metodoPago() == MetodoPago.YAPE && (r.numeroOperacion() == null || r.numeroOperacion().isBlank())) {
            throw new ReglaNegocioException("Ingrese el N.° de operación de su Yape/Plin");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setTipoEntrega(r.tipoEntrega());
        pedido.setDireccionEntrega(r.tipoEntrega() == TipoEntrega.DELIVERY ? r.direccionEntrega().trim() : null);
        pedido.setReferencia(vacioANull(r.referencia()));
        pedido.setTelefonoContacto(r.telefonoContacto());
        pedido.setMetodoPago(r.metodoPago());
        pedido.setNumeroOperacion(r.metodoPago() == MetodoPago.YAPE ? r.numeroOperacion().trim() : null);
        pedido.setNotas(vacioANull(r.notas()));

        Set<Long> vistos = new HashSet<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemVentaRequest item : r.items()) {
            if (!vistos.add(item.productoId())) {
                throw new ReglaNegocioException("Hay un producto repetido en el carrito");
            }
            Producto producto = productoRepository.buscarParaActualizarStock(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + item.productoId() + " no existe"));
            if (!producto.getActivo()) {
                throw new ReglaNegocioException("'" + producto.getNombre() + "' ya no está disponible");
            }
            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Solo quedan " + producto.getStock() + " unidad(es) de '"
                        + producto.getNombre() + "'. Ajuste la cantidad en su carrito.");
            }
            producto.setStock(producto.getStock() - item.cantidad()); // se reserva el stock
            DetallePedido detalle = new DetallePedido(producto, item.cantidad(), producto.getPrecioFinal());
            pedido.agregarDetalle(detalle);
            subtotal = subtotal.add(detalle.getSubtotal());
        }

        BigDecimal envio = (r.tipoEntrega() == TipoEntrega.DELIVERY && subtotal.compareTo(deliveryGratisDesde) < 0)
                ? costoDelivery : BigDecimal.ZERO;
        pedido.setSubtotal(subtotal);
        pedido.setCostoEnvio(envio);
        pedido.setTotal(subtotal.add(envio));

        Pedido guardado = pedidoRepository.save(pedido);
        guardado.setCodigo(String.format("PED-%06d", guardado.getId()));
        return PedidoResponse.desde(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String username) {
        Cliente cliente = clientePorUsuario(username);
        return pedidoRepository.buscarPorCliente(cliente.getId()).stream().map(PedidoResponse::desde).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PedidoResponse cancelarPorCliente(Long id, String username) {
        Pedido pedido = buscar(id);
        verificarDueno(pedido, username);
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ReglaNegocioException("Solo puede cancelar pedidos pendientes. Comuníquese con la bodega.");
        }
        cancelar(pedido, "Cancelado por el cliente");
        return PedidoResponse.desde(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String username, boolean esPersonal) {
        Pedido pedido = buscar(id);
        if (!esPersonal) verificarDueno(pedido, username);
        return PedidoResponse.desde(pedido);
    }

    // ======================= PERSONAL =======================

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(EstadoPedido estado) {
        List<Pedido> pedidos = estado == null ? pedidoRepository.findAllByOrderByFechaDesc() : pedidoRepository.buscarPorEstado(estado);
        return pedidos.stream().map(PedidoResponse::desde).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PedidoResponse cambiarEstado(Long id, CambioEstadoPedidoRequest r, String username) {
        Pedido pedido = buscar(id);
        EstadoPedido actual = pedido.getEstado();
        if (!TRANSICIONES.get(actual).contains(r.estado())) {
            throw new ReglaNegocioException("No se puede pasar un pedido de " + actual + " a " + r.estado());
        }
        switch (r.estado()) {
            case CANCELADO -> {
                if (r.motivo() == null || r.motivo().isBlank()) {
                    throw new ReglaNegocioException("Indique el motivo de la cancelación");
                }
                cancelar(pedido, r.motivo().trim());
            }
            case ENTREGADO -> {
                pedido.setVenta(ventaService.registrarDesdePedido(pedido, username)); // emite el comprobante
                pedido.setEstado(EstadoPedido.ENTREGADO);
            }
            default -> pedido.setEstado(r.estado());
        }
        return PedidoResponse.desde(pedido);
    }

    // ======================= Utilidades =======================

    /** Devuelve al inventario lo reservado por el pedido. */
    private void cancelar(Pedido pedido, String motivo) {
        for (DetallePedido d : pedido.getDetalles()) {
            Producto producto = productoRepository.buscarParaActualizarStock(d.getProducto().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
            producto.setStock(producto.getStock() + d.getCantidad());
        }
        pedido.setEstado(EstadoPedido.CANCELADO);
        pedido.setMotivoCancelacion(motivo);
    }

    private void verificarDueno(Pedido pedido, String username) {
        Usuario cuenta = pedido.getCliente().getUsuario();
        if (cuenta == null || !cuenta.getUsername().equals(username)) {
            throw new AccessDeniedException("Este pedido no le pertenece");
        }
    }

    private Cliente clientePorUsuario(String username) {
        return clienteRepository.findByUsuario_Username(username)
                .orElseThrow(() -> new ReglaNegocioException("Su usuario no está vinculado a un cliente"));
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido con id " + id + " no existe"));
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
