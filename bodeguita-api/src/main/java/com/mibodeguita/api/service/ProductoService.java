package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.ProductoRequest;
import com.mibodeguita.api.dto.ProductoResponse;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato del servicio de productos.
 * Tiene dos implementaciones: la real (ProductoServiceImpl) y el
 * DECORADOR de auditoría que la envuelve (ProductoServiceAuditoriaDecorator).
 */
public interface ProductoService {
    List<ProductoResponse> listar();
    List<ProductoResponse> buscar(String texto);
    List<ProductoResponse> listarPorCategoria(Long categoriaId);
    List<ProductoResponse> listarPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo);
    List<ProductoResponse> listarStockBajo();
    ProductoResponse obtener(Long id);
    ProductoResponse crear(ProductoRequest request);
    ProductoResponse actualizar(Long id, ProductoRequest request);
    void eliminar(Long id);
    ProductoResponse actualizarImagen(Long id, MultipartFile archivo);
    ProductoResponse eliminarImagen(Long id);
}
