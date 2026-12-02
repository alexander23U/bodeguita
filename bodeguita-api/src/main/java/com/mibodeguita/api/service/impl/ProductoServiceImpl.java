package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.ProductoRequest;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.entity.Categoria;
import com.mibodeguita.api.entity.Producto;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.CategoriaRepository;
import com.mibodeguita.api.repository.DetalleVentaRepository;
import com.mibodeguita.api.repository.ProductoRepository;
import com.mibodeguita.api.service.ImagenProductoService;
import com.mibodeguita.api.service.ProductoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación REAL de la lógica de productos.
 * Se registra con el nombre "productoServiceBase" porque el bean principal
 * (@Primary) es el decorador de auditoría que la envuelve.
 */
@Service("productoServiceBase")
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ImagenProductoService imagenService;

    public ProductoServiceImpl(ProductoRepository productoRepository,
                               CategoriaRepository categoriaRepository,
                               DetalleVentaRepository detalleVentaRepository,
                               ImagenProductoService imagenService) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.imagenService = imagenService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAllByOrderByNombreAsc().stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String texto) {
        return productoRepository.buscarPorTexto(texto.trim()).stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        return productoRepository.buscarPorCategoria(categoriaId).stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo) {
        if (minimo.compareTo(maximo) > 0) {
            throw new ReglaNegocioException("El precio mínimo no puede ser mayor que el máximo");
        }
        return productoRepository.buscarPorRangoDePrecio(minimo, maximo).stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarStockBajo() {
        return productoRepository.buscarConStockBajo().stream().map(ProductoResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + codigo);
        }
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        copiarDatos(request, producto);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        String codigo = request.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ReglaNegocioException("Ya existe otro producto con el código " + codigo);
        }
        producto.setCodigo(codigo);
        copiarDatos(request, producto);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        if (detalleVentaRepository.existsByProductoId(id)) {
            throw new ReglaNegocioException("No se puede eliminar '" + producto.getNombre()
                    + "' porque tiene ventas registradas. Desactívelo para dejar de venderlo.");
        }
        productoRepository.delete(producto);
        imagenService.eliminar(producto.getImagen());
    }

    /** Sube (o reemplaza) la foto del producto. */
    @Override
    @Transactional
    public ProductoResponse actualizarImagen(Long id, MultipartFile archivo) {
        Producto producto = buscarEntidad(id);
        String anterior = producto.getImagen();
        producto.setImagen(imagenService.guardar(id, archivo));
        imagenService.eliminar(anterior);
        return ProductoResponse.desde(producto);
    }

    @Override
    @Transactional
    public ProductoResponse eliminarImagen(Long id) {
        Producto producto = buscarEntidad(id);
        imagenService.eliminar(producto.getImagen());
        producto.setImagen(null);
        return ProductoResponse.desde(producto);
    }

    private void copiarDatos(ProductoRequest request, Producto producto) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría con id " + request.categoriaId() + " no existe"));
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        if (request.precioOferta() != null && request.precioOferta().compareTo(request.precio()) >= 0) {
            throw new ReglaNegocioException("El precio de oferta debe ser menor que el precio normal (S/ " + request.precio() + ")");
        }
        producto.setPrecioOferta(request.precioOferta());
        producto.setStock(request.stock());
        producto.setStockMinimo(request.stockMinimo());
        producto.setActivo(request.activo() == null || request.activo());
        producto.setCategoria(categoria);
    }

    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + id + " no existe"));
    }
}
