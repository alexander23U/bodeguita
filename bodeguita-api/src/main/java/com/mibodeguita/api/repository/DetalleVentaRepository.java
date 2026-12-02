package com.mibodeguita.api.repository;

import com.mibodeguita.api.dto.ProductoVendidoResponse;
import com.mibodeguita.api.entity.DetalleVenta;
import com.mibodeguita.api.entity.EstadoVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    boolean existsByProductoId(Long productoId);

    /**
     * JPQL con agregación y "constructor expression": devuelve directamente
     * el DTO con los productos más vendidos (SUM + GROUP BY + ORDER BY).
     */
    @Query("SELECT new com.mibodeguita.api.dto.ProductoVendidoResponse(" +
           "       d.producto.id, d.producto.nombre, SUM(d.cantidad), SUM(d.subtotal)) " +
           "FROM DetalleVenta d " +
           "WHERE d.venta.estado = :estado " +
           "GROUP BY d.producto.id, d.producto.nombre " +
           "ORDER BY SUM(d.cantidad) DESC")
    List<ProductoVendidoResponse> topProductosVendidos(@Param("estado") EstadoVenta estado, Pageable pageable);
}
