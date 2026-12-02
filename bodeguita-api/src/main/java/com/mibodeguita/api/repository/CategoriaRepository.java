package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * PATRÓN REPOSITORY: abstrae el acceso a datos de Categoria.
 * JpaRepository ya provee save, findById, findAll, deleteById, count, etc.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<Categoria> findAllByOrderByNombreAsc();

    // JPQL con parámetro nombrado: cantidad de productos de una categoría
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.categoria.id = :categoriaId")
    long contarProductos(@Param("categoriaId") Long categoriaId);
}
