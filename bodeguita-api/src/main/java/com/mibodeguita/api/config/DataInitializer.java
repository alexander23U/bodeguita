package com.mibodeguita.api.config;

import com.mibodeguita.api.dto.ItemVentaRequest;
import com.mibodeguita.api.dto.PedidoRequest;
import com.mibodeguita.api.dto.VentaRequest;
import com.mibodeguita.api.entity.*;
import com.mibodeguita.api.repository.*;
import com.mibodeguita.api.service.PedidoService;
import com.mibodeguita.api.service.VentaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Carga datos de demostración la PRIMERA vez que se ejecuta la aplicación
 * (si las tablas están vacías): usuarios, categorías, productos, clientes y
 * algunas ventas de ejemplo de una bodega de Cajamarca.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final VentaRepository ventaRepository;
    private final VentaService ventaService;
    private final PasswordEncoder passwordEncoder;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    @Value("${app.seed.enabled:true}")
    private boolean habilitado;

    public DataInitializer(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository, ClienteRepository clienteRepository,
                           VentaRepository ventaRepository, VentaService ventaService,
                           PasswordEncoder passwordEncoder, PedidoRepository pedidoRepository,
                           PedidoService pedidoService) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.ventaRepository = ventaRepository;
        this.ventaService = ventaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!habilitado) return;
        crearUsuarios();
        crearCatalogo();
        crearClientes();
        crearVentasDeEjemplo();
        crearOfertas();
        crearClienteWeb();
        crearPedidoDeEjemplo();
    }

    /** Algunas ofertas para la vitrina de la tienda en línea. */
    private void crearOfertas() {
        if (productoRepository.findAll().stream().anyMatch(Producto::tieneOferta)) return;
        Map<String, String> ofertas = Map.of("BEB-001", "6.50", "LAC-001", "3.90", "SNK-001", "2.50",
                "LIM-001", "9.90", "LAC-003", "5.90");
        productoRepository.findAll().forEach(p -> {
            String oferta = ofertas.get(p.getCodigo());
            if (oferta != null) {
                p.setPrecioOferta(new BigDecimal(oferta));
                productoRepository.save(p);
            }
        });
        log.info("Ofertas de demostración: {} productos", ofertas.size());
    }

    /** Cuenta web de prueba: cliente@example.com / cliente123 (vinculada a Rosa Quispe). */
    private void crearClienteWeb() {
        if (usuarioRepository.existsByRol(Rol.CLIENTE)) return;
        clienteRepository.findByNumeroDocumento("45871236").ifPresent(cliente -> {
            if (cliente.getUsuario() != null) return;
            Usuario cuenta = new Usuario("cli45871236", passwordEncoder.encode("cliente123"),
                    cliente.getNombreCompleto(), Rol.CLIENTE);
            cuenta.setEmail("cliente@example.com");
            usuarioRepository.save(cuenta);
            cliente.setUsuario(cuenta);
            clienteRepository.save(cliente);
            log.info("Cliente web creado -> cliente@example.com / cliente123");
        });
    }

    private void crearPedidoDeEjemplo() {
        if (pedidoRepository.count() > 0 || clienteRepository.findByUsuario_Username("cli45871236").isEmpty()) return;
        try {
            pedidoService.crear("cli45871236", new PedidoRequest(TipoEntrega.DELIVERY,
                    "Jr. Amalia Puga 320, Cajamarca", "Frente a la plaza, puerta verde", "976123456",
                    MetodoPago.YAPE, "10293847", "Tocar el timbre",
                    List.of(item("ABA-001", 1), item("LAC-002", 1), item("BEB-001", 2))));
            log.info("Pedido web de demostración registrado (PENDIENTE)");
        } catch (Exception e) {
            log.warn("No se pudo registrar el pedido de ejemplo: {}", e.getMessage());
        }
    }

    private void crearUsuarios() {
        if (usuarioRepository.count() > 0) return;
        usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"),
                "Administrador de Mi Bodeguita", Rol.ADMIN));
        usuarioRepository.save(new Usuario("vendedor", passwordEncoder.encode("vendedor123"),
                "Rosa Huamán Cerna", Rol.VENDEDOR));
        log.info("Usuarios creados -> admin/admin123 (ADMIN) y vendedor/vendedor123 (VENDEDOR)");
    }

    private void crearCatalogo() {
        if (categoriaRepository.count() > 0) return;

        Categoria abarrotes = categoriaRepository.save(new Categoria("Abarrotes", "Arroz, azúcar, aceite, fideos y conservas"));
        Categoria bebidas = categoriaRepository.save(new Categoria("Bebidas", "Gaseosas, aguas, jugos y cervezas"));
        Categoria lacteos = categoriaRepository.save(new Categoria("Lácteos", "Leche, quesos y derivados de Cajamarca"));
        Categoria limpieza = categoriaRepository.save(new Categoria("Limpieza", "Detergentes, lejía y artículos de aseo"));
        Categoria snacks = categoriaRepository.save(new Categoria("Snacks y golosinas", "Galletas, piqueos y dulces"));
        Categoria panaderia = categoriaRepository.save(new Categoria("Panadería", "Pan del día y bizcochos"));

        productoRepository.saveAll(List.of(
            p("ABA-001", "Arroz Costeño extra 5 kg", "24.90", 30, 10, abarrotes),
            p("ABA-002", "Azúcar rubia 1 kg", "4.20", 50, 15, abarrotes),
            p("ABA-003", "Aceite vegetal Primor 1 L", "10.50", 25, 8, abarrotes),
            p("ABA-004", "Fideos spaghetti Don Vittorio 500 g", "3.80", 40, 12, abarrotes),
            p("ABA-005", "Atún en trozos Florida 170 g", "6.50", 6, 10, abarrotes),
            p("BEB-001", "Inca Kola 1.5 L", "7.50", 36, 12, bebidas),
            p("BEB-002", "Agua San Luis sin gas 625 ml", "1.80", 48, 24, bebidas),
            p("BEB-003", "Cerveza Cristal 650 ml", "6.80", 4, 12, bebidas),
            p("LAC-001", "Leche Gloria evaporada 400 g", "4.30", 60, 24, lacteos),
            p("LAC-002", "Queso mantecoso de Cajamarca 1 kg", "28.00", 8, 5, lacteos),
            p("LAC-003", "Manjar blanco 250 g", "7.00", 12, 6, lacteos),
            p("LAC-004", "Yogurt Gloria fresa 1 L", "7.90", 3, 6, lacteos),
            p("LIM-001", "Detergente Bolívar 800 g", "11.90", 15, 6, limpieza),
            p("LIM-002", "Lejía Clorox 1 L", "4.50", 20, 8, limpieza),
            p("SNK-001", "Galletas Soda Field paquete x6", "3.00", 30, 10, snacks),
            p("SNK-002", "Papas Lay's clásicas 42 g", "2.50", 25, 10, snacks),
            p("PAN-001", "Pan francés (unidad)", "0.30", 200, 50, panaderia),
            p("PAN-002", "Rosquitas de manteca 250 g", "5.50", 15, 5, panaderia)
        ));
        log.info("Catálogo de demostración creado: 6 categorías y 18 productos");
    }

    private void crearClientes() {
        if (clienteRepository.count() > 0) return;
        clienteRepository.saveAll(List.of(
            new Cliente("45871236", "Rosa Elena", "Quispe Huamán", "976123456", "rosa.quispe@example.com", "Jr. Amalia Puga 320, Cajamarca"),
            new Cliente("47125896", "Carlos Alberto", "Chávez Rojas", "965478123", null, "Av. Atahualpa 1050, Cajamarca"),
            new Cliente("72589641", "María Fernanda", "Sánchez Vargas", "949856321", "maria.sanchez@example.com", "Jr. Del Comercio 515, Cajamarca"),
            new Cliente("20605478912", "Restaurante El Cumbe S.A.C.", null, "976554433", "compras.elcumbe@example.com", "Av. Vía de Evitamiento Norte 890, Cajamarca")
        ));
        log.info("Clientes de demostración creados: 4");
    }

    private void crearVentasDeEjemplo() {
        if (ventaRepository.count() > 0) return;
        try {
            Long rosa = clienteRepository.findByNumeroDocumento("45871236").orElseThrow().getId();
            Long cumbe = clienteRepository.findByNumeroDocumento("20605478912").orElseThrow().getId();
            ventaService.registrar(new VentaRequest(TipoComprobante.BOLETA, rosa, List.of(
                    item("ABA-001", 1), item("LAC-001", 3), item("PAN-001", 10))), "vendedor");
            ventaService.registrar(new VentaRequest(TipoComprobante.TICKET, null, List.of(
                    item("BEB-001", 2), item("SNK-002", 2))), "vendedor");
            ventaService.registrar(new VentaRequest(TipoComprobante.FACTURA, cumbe, List.of(
                    item("LAC-002", 2), item("ABA-003", 3), item("ABA-002", 5))), "admin");
            log.info("Ventas de demostración registradas: 3 (boleta, ticket y factura)");
        } catch (Exception e) {
            log.warn("No se pudieron registrar las ventas de ejemplo: {}", e.getMessage());
        }
    }

    private ItemVentaRequest item(String codigo, int cantidad) {
        Long id = productoRepository.findAll().stream()
                .filter(p -> p.getCodigo().equals(codigo)).findFirst().orElseThrow().getId();
        return new ItemVentaRequest(id, cantidad);
    }

    private Producto p(String codigo, String nombre, String precio, int stock, int stockMinimo, Categoria categoria) {
        return new Producto(codigo, nombre, null, new BigDecimal(precio), stock, stockMinimo, categoria);
    }
}
