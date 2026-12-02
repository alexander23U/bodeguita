package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.CambioEstadoPedidoRequest;
import com.mibodeguita.api.dto.PedidoRequest;
import com.mibodeguita.api.dto.PedidoResponse;
import com.mibodeguita.api.entity.EstadoPedido;
import com.mibodeguita.api.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Pedidos de la tienda en línea.
 *  - CLIENTE: crea, consulta y cancela SUS pedidos.
 *  - ADMIN / VENDEDOR: listan todos y cambian su estado.
 * (Los permisos por ruta están en SecurityConfig.)
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // ---------- CLIENTE ----------
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(auth.getName(), request));
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> misPedidos(Authentication auth) {
        return pedidoService.misPedidos(auth.getName());
    }

    @PutMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable("id") Long id, Authentication auth) {
        return pedidoService.cancelarPorCliente(id, auth.getName());
    }

    /** Cliente: solo el suyo. Personal: cualquiera. */
    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable("id") Long id, Authentication auth) {
        boolean esPersonal = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));
        return pedidoService.obtener(id, auth.getName(), esPersonal);
    }

    // ---------- ADMIN / VENDEDOR ----------
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(value = "estado", required = false) EstadoPedido estado) {
        return pedidoService.listar(estado);
    }

    @PutMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable("id") Long id,
                                        @Valid @RequestBody CambioEstadoPedidoRequest request, Authentication auth) {
        return pedidoService.cambiarEstado(id, request, auth.getName());
    }
}
