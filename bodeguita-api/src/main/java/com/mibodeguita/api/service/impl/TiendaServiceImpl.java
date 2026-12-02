package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.CategoriaResponse;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.dto.ProductoVendidoResponse;
import com.mibodeguita.api.dto.TiendaConfigResponse;
import com.mibodeguita.api.entity.EstadoVenta;
import com.mibodeguita.api.entity.Producto;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.repository.CategoriaRepository;
import com.mibodeguita.api.repository.DetalleVentaRepository;
import com.mibodeguita.api.repository.ProductoRepository;
import com.mibodeguita.api.service.TiendaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TiendaServiceImpl implements TiendaService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final TiendaConfigResponse config;

    public TiendaServiceImpl(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                             DetalleVentaRepository detalleVentaRepository,
                             @Value("${app.tienda.costo-delivery:5.00}") BigDecimal costoDelivery,
                             @Value("${app.tienda.delivery-gratis-desde:80.00}") BigDecimal gratisDesde,
                             @Value("${app.tienda.yape-numero:9XX XXX XXX}") String yapeNumero,
                             @Value("${app.tienda.yape-titular:Mi Bodeguita}") String yapeTitular,
                             @Value("${app.tienda.whatsapp:}") String whatsapp,
                             @Value("${app.tienda.direccion:Cajamarca}") String direccion,
                             @Value("${app.tienda.horario:Lunes a domingo}") String horario) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.config = new TiendaConfigResponse(costoDelivery, gratisDesde, yapeNumero, yapeTitular, whatsapp, direccion, horario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> catalogo(String texto, Long categoriaId, boolean soloOfertas, String orden) {
        Sort sort = switch (orden == null ? "" : orden) {
            case "precio-asc" -> Sort.by("precio").ascending();
            case "precio-desc" -> Sort.by("precio").descending();
            case "nuevos" -> Sort.by("fechaRegistro").descending();
            default -> Sort.by("nombre").ascending();
        };
        return productoRepository.catalogoTienda(texto == null ? "" : texto.trim(),
                        categoriaId == null ? 0L : categoriaId, soloOfertas, sort)
                .stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse producto(Long id) {
        Producto p = productoRepository.findById(id)
                .filter(Producto::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto no está disponible"));
        return ProductoResponse.desde(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                .map(CategoriaResponse::desde).toList();
    }

    /** Reutiliza la consulta JPQL de agregación (SUM/GROUP BY) del reporte de ventas. */
    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> masVendidos(int limite) {
        List<ProductoVendidoResponse> top = detalleVentaRepository
                .topProductosVendidos(EstadoVenta.REGISTRADA, PageRequest.of(0, Math.max(1, Math.min(limite, 12))));
        List<ProductoResponse> resultado = new ArrayList<>();
        for (ProductoVendidoResponse t : top) {
            Optional<Producto> producto = productoRepository.findById(t.productoId());
            if (producto.isPresent() && Boolean.TRUE.equals(producto.get().getActivo())) {
                resultado.add(ProductoResponse.desde(producto.get()));
            }
        }
        return resultado;
    }

    @Override
    public TiendaConfigResponse configuracion() {
        return config;
    }
}
