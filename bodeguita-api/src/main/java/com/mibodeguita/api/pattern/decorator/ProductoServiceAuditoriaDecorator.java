package com.mibodeguita.api.pattern.decorator;

import com.mibodeguita.api.dto.ProductoRequest;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.service.ProductoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * PATRÓN DECORADOR (Decorator).
 *
 * Implementa la MISMA interfaz que el servicio real (ProductoService) y lo
 * envuelve para AGREGAR comportamiento sin modificar su código:
 *   - registra en el log qué usuario hizo cada operación sobre el inventario,
 *   - mide el tiempo de respuesta de cada operación.
 *
 * Al ser @Primary, los controladores reciben este decorador; él delega
 * el trabajo real al bean "productoServiceBase" (ProductoServiceImpl).
 */
@Service
@Primary
public class ProductoServiceAuditoriaDecorator implements ProductoService {

    private static final Logger log = LoggerFactory.getLogger("AUDITORIA-INVENTARIO");

    private final ProductoService delegado;

    public ProductoServiceAuditoriaDecorator(@Qualifier("productoServiceBase") ProductoService delegado) {
        this.delegado = delegado;
    }

    // ---------- Consultas: solo se mide el tiempo ----------
    @Override
    public List<ProductoResponse> listar() {
        return medir("listar productos", delegado::listar);
    }

    @Override
    public List<ProductoResponse> buscar(String texto) {
        return medir("buscar '" + texto + "'", () -> delegado.buscar(texto));
    }

    @Override
    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        return medir("listar por categoría " + categoriaId, () -> delegado.listarPorCategoria(categoriaId));
    }

    @Override
    public List<ProductoResponse> listarPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo) {
        return medir("rango de precio " + minimo + "-" + maximo, () -> delegado.listarPorRangoDePrecio(minimo, maximo));
    }

    @Override
    public List<ProductoResponse> listarStockBajo() {
        return medir("productos con stock bajo", delegado::listarStockBajo);
    }

    @Override
    public ProductoResponse obtener(Long id) {
        return medir("obtener producto " + id, () -> delegado.obtener(id));
    }

    // ---------- Operaciones que modifican el inventario: se auditan ----------
    @Override
    public ProductoResponse crear(ProductoRequest request) {
        ProductoResponse creado = medir("crear producto", () -> delegado.crear(request));
        log.info("[{}] CREÓ el producto {} - {} (stock inicial {})",
                usuarioActual(), creado.codigo(), creado.nombre(), creado.stock());
        return creado;
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        ProductoResponse antes = delegado.obtener(id);
        ProductoResponse despues = medir("actualizar producto " + id, () -> delegado.actualizar(id, request));
        log.info("[{}] ACTUALIZÓ el producto {}: precio {} -> {}, stock {} -> {}",
                usuarioActual(), despues.codigo(), antes.precio(), despues.precio(), antes.stock(), despues.stock());
        return despues;
    }

    @Override
    public void eliminar(Long id) {
        ProductoResponse antes = delegado.obtener(id);
        medir("eliminar producto " + id, () -> { delegado.eliminar(id); return null; });
        log.warn("[{}] ELIMINÓ el producto {} - {}", usuarioActual(), antes.codigo(), antes.nombre());
    }

    @Override
    public ProductoResponse actualizarImagen(Long id, MultipartFile archivo) {
        ProductoResponse actualizado = medir("subir imagen " + id, () -> delegado.actualizarImagen(id, archivo));
        log.info("[{}] CAMBIÓ la imagen del producto {} ({} KB)", usuarioActual(), actualizado.codigo(),
                archivo.getSize() / 1024);
        return actualizado;
    }

    @Override
    public ProductoResponse eliminarImagen(Long id) {
        ProductoResponse actualizado = medir("quitar imagen " + id, () -> delegado.eliminarImagen(id));
        log.info("[{}] QUITÓ la imagen del producto {}", usuarioActual(), actualizado.codigo());
        return actualizado;
    }

    // ---------- Utilidades del decorador ----------
    private <T> T medir(String operacion, Supplier<T> accion) {
        long inicio = System.currentTimeMillis();
        try {
            return accion.get();
        } finally {
            log.debug("{} ejecutado en {} ms", operacion, System.currentTimeMillis() - inicio);
        }
    }

    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : "sistema";
    }
}
