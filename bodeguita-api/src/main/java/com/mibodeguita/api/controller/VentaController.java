package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.VentaRequest;
import com.mibodeguita.api.dto.VentaResponse;
import com.mibodeguita.api.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    /**
     * GET /api/ventas                                   -> todas
     * GET /api/ventas?desde=2026-11-01&hasta=2026-11-30 -> JPQL BETWEEN por fechas
     */
    @GetMapping
    public List<VentaResponse> listar(
            @RequestParam(value = "desde", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(value = "hasta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (desde != null && hasta != null) return ventaService.listarPorRangoDeFechas(desde, hasta);
        return ventaService.listar();
    }

    /** Named Query Venta.buscarPorCliente. */
    @GetMapping("/cliente/{clienteId}")
    public List<VentaResponse> porCliente(@PathVariable("clienteId") Long clienteId) {
        return ventaService.listarPorCliente(clienteId);
    }

    /** Named Query Venta.buscarPorVendedor: ventas del usuario que inició sesión. */
    @GetMapping("/mis-ventas")
    public List<VentaResponse> misVentas(Authentication authentication) {
        return ventaService.listarPorVendedor(authentication.getName());
    }

    @GetMapping("/{id}")
    public VentaResponse obtener(@PathVariable("id") Long id) {
        return ventaService.obtener(id);
    }

    /** Transacción: registra la venta y descuenta stock (todo o nada). */
    @PostMapping
    public ResponseEntity<VentaResponse> registrar(@Valid @RequestBody VentaRequest request,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ventaService.registrar(request, authentication.getName()));
    }

    /** Transacción (solo ADMIN): anula la venta y devuelve el stock. */
    @PutMapping("/{id}/anular")
    public VentaResponse anular(@PathVariable("id") Long id) {
        return ventaService.anular(id);
    }
}
