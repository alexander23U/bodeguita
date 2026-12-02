package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * PATRÓN REPOSITORY para Producto.
 * Combina: métodos derivados del nombre, consultas JPQL (@Query)
 * y Named Queries declaradas en la entidad.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // ---------- Consultas derivadas (Spring Data genera el JPQL) ----------
    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    List<Producto> findAllByOrderByNombreAsc();

    long countByActivoTrue();

    // ---------- JPQL con parámetros nombrados ----------

    /** Búsqueda por nombre o código (LIKE, sin distinguir mayúsculas). */
    @Query("SELECT p FROM Producto p " +
           "WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "   OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY p.nombre")
    List<Producto> buscarPorTexto(@Param("texto") String texto);

    /** Productos activos cuyo stock llegó al mínimo: lista de reposición. */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockMinimo ORDER BY p.stock ASC")
    List<Producto> buscarConStockBajo();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.activo = true AND p.stock <= p.stockMinimo")
    long contarConStockBajo();

    /**
     * Bloquea la fila del producto mientras dura la transacción de venta
     * (evita que dos cajeros vendan el mismo último producto a la vez).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> buscarParaActualizarStock(@Param("id") Long id);

    /**
     * Catálogo de la TIENDA EN LÍNEA (JPQL con parámetros nombrados y orden dinámico):
     * solo productos y categorías activos; filtro opcional por texto, categoría y ofertas.
     * (texto = "" y categoriaId = 0 significan "sin filtro").
     */
    @Query("SELECT p FROM Producto p " +
           "WHERE p.activo = true AND p.categoria.activo = true " +
           "  AND (:categoriaId = 0 OR p.categoria.id = :categoriaId) " +
           "  AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "  AND (:soloOfertas = false OR (p.precioOferta IS NOT NULL AND p.precioOferta < p.precio))")
    List<Producto> catalogoTienda(@Param("texto") String texto,
                                  @Param("categoriaId") Long categoriaId,
                                  @Param("soloOfertas") boolean soloOfertas,
                                  Sort orden);

    // ---------- NAMED QUERIES (declaradas con @NamedQuery en Producto) ----------
    List<Producto> buscarPorCategoria(@Param("categoriaId") Long categoriaId);

    List<Producto> buscarPorRangoDePrecio(@Param("minimo") BigDecimal minimo, @Param("maximo") BigDecimal maximo);
}
