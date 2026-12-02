package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.ProductoRequest;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    // Se inyecta el bean @Primary: el DECORADOR de auditoría
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /**
     * GET /api/productos                 -> todos
     * GET /api/productos?buscar=arroz    -> JPQL LIKE por nombre o código
     * GET /api/productos?categoriaId=2   -> Named Query Producto.buscarPorCategoria
     */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(value = "buscar", required = false) String buscar,
                                         @RequestParam(value = "categoriaId", required = false) Long categoriaId) {
        if (buscar != null && !buscar.isBlank()) return productoService.buscar(buscar);
        if (categoriaId != null) return productoService.listarPorCategoria(categoriaId);
        return productoService.listar();
    }

    /** JPQL: productos cuyo stock llegó al mínimo. */
    @GetMapping("/stock-bajo")
    public List<ProductoResponse> stockBajo() {
        return productoService.listarStockBajo();
    }

    /** Named Query Producto.buscarPorRangoDePrecio. */
    @GetMapping("/rango-precio")
    public List<ProductoResponse> porRangoDePrecio(@RequestParam("min") BigDecimal minimo,
                                                   @RequestParam("max") BigDecimal maximo) {
        return productoService.listarPorRangoDePrecio(minimo, maximo);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable("id") Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable("id") Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Sube la foto del producto (multipart/form-data, campo "archivo"). Solo ADMIN. */
    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductoResponse subirImagen(@PathVariable("id") Long id, @RequestParam("archivo") MultipartFile archivo) {
        return productoService.actualizarImagen(id, archivo);
    }

    @DeleteMapping("/{id}/imagen")
    public ProductoResponse quitarImagen(@PathVariable("id") Long id) {
        return productoService.eliminarImagen(id);
    }
}
