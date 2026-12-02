package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.ClienteRequest;
import com.mibodeguita.api.dto.ClienteResponse;
import com.mibodeguita.api.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(value = "buscar", required = false) String buscar) {
        return (buscar != null && !buscar.isBlank()) ? clienteService.buscar(buscar) : clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse obtener(@PathVariable("id") Long id) {
        return clienteService.obtener(id);
    }

    /** Búsqueda rápida en caja por DNI o RUC. */
    @GetMapping("/documento/{numero}")
    public ClienteResponse obtenerPorDocumento(@PathVariable("numero") String numero) {
        return clienteService.obtenerPorDocumento(numero);
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(request));
    }

    @PutMapping("/{id}")
    public ClienteResponse actualizar(@PathVariable("id") Long id, @Valid @RequestBody ClienteRequest request) {
        return clienteService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
