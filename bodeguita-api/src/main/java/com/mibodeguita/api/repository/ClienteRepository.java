package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByNumeroDocumento(String numeroDocumento);

    /** Cliente dueño de la cuenta web (navega la relación Cliente.usuario). */
    Optional<Cliente> findByUsuario_Username(String username);

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Long id);

    List<Cliente> findAllByOrderByNombresAsc();

    // JPQL: busca por nombres, apellidos o número de documento
    @Query("SELECT c FROM Cliente c " +
           "WHERE LOWER(c.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "   OR LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "   OR c.numeroDocumento LIKE CONCAT('%', :texto, '%') " +
           "ORDER BY c.nombres")
    List<Cliente> buscarPorTexto(@Param("texto") String texto);
}
