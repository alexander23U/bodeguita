package com.mibodeguita.api.repository;

import com.mibodeguita.api.entity.Rol;
import com.mibodeguita.api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Usuario> findAllByOrderByUsernameAsc();

    /** Personal de la bodega (excluye las cuentas de clientes). */
    List<Usuario> findByRolNotOrderByUsernameAsc(Rol rol);

    boolean existsByRol(Rol rol);
}
