package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.EstadoPedido;
import com.mibodeguita.api.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findAllByOrderByFechaDesc();

    long countByEstado(EstadoPedido estado);

    boolean existsByClienteId(Long clienteId);

    // ---------- NAMED QUERIES (declaradas con @NamedQuery en Pedido) ----------
    List<Pedido> buscarPorCliente(@Param("clienteId") Long clienteId);

    List<Pedido> buscarPorEstado(@Param("estado") EstadoPedido estado);
}
