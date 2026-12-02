package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.CategoriaResponse;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.dto.TiendaConfigResponse;
import com.mibodeguita.api.service.TiendaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints PÚBLICOS de la tienda en línea: cualquiera puede ver el catálogo sin iniciar sesión. */
@RestController
@RequestMapping("/api/tienda")
public class TiendaController {

    private final TiendaService tiendaService;

    public TiendaController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    /** GET /api/tienda/productos?buscar=&categoriaId=&ofertas=true&orden=precio-asc|precio-desc|nuevos|nombre */
    @GetMapping("/productos")
    public List<ProductoResponse> catalogo(@RequestParam(value = "buscar", required = false) String buscar,
                                           @RequestParam(value = "categoriaId", required = false) Long categoriaId,
                                           @RequestParam(value = "ofertas", defaultValue = "false") boolean ofertas,
                                           @RequestParam(value = "orden", required = false) String orden) {
        return tiendaService.catalogo(buscar, categoriaId, ofertas, orden);
    }

    @GetMapping("/productos/{id}")
    public ProductoResponse producto(@PathVariable("id") Long id) {
        return tiendaService.producto(id);
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return tiendaService.categorias();
    }

    @GetMapping("/mas-vendidos")
    public List<ProductoResponse> masVendidos(@RequestParam(value = "limite", defaultValue = "8") int limite) {
        return tiendaService.masVendidos(limite);
    }

    @GetMapping("/config")
    public TiendaConfigResponse configuracion() {
        return tiendaService.configuracion();
    }
}
