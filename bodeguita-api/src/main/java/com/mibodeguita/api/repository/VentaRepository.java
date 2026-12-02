package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.EstadoVenta;
import com.mibodeguita.api.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findAllByOrderByFechaDesc();

    boolean existsByClienteId(Long clienteId);

    boolean existsByUsuarioId(Long usuarioId);

    // ---------- JPQL con parámetros nombrados ----------

    @Query("SELECT v FROM Venta v WHERE v.fecha BETWEEN :inicio AND :fin ORDER BY v.fecha DESC")
    List<Venta> buscarPorRangoDeFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    /** Último correlativo usado en una serie (B001, F001, T001). */
    @Query("SELECT COALESCE(MAX(v.numero), 0) FROM Venta v WHERE v.serie = :serie")
    Integer ultimoNumeroDeSerie(@Param("serie") String serie);

    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.estado = :estado AND v.fecha BETWEEN :inicio AND :fin")
    BigDecimal sumarTotalEntreFechas(@Param("estado") EstadoVenta estado,
                                     @Param("inicio") LocalDateTime inicio,
                                     @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(v) FROM Venta v WHERE v.estado = :estado AND v.fecha BETWEEN :inicio AND :fin")
    long contarEntreFechas(@Param("estado") EstadoVenta estado,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fin") LocalDateTime fin);

    // ---------- NAMED QUERIES (declaradas con @NamedQuery en Venta) ----------
    List<Venta> buscarPorCliente(@Param("clienteId") Long clienteId);

    List<Venta> buscarPorVendedor(@Param("username") String username);
}
