package com.mibodeguita.api.controller;

import com.mibodeguita.api.dto.ProductoVendidoResponse;
import com.mibodeguita.api.dto.ResumenResponse;
import com.mibodeguita.api.service.ReporteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    /** Indicadores del día para el dashboard. */
    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        return reporteService.resumenDelDia();
    }

    /** JPQL con SUM / GROUP BY: productos más vendidos (solo ADMIN). */
    @GetMapping("/top-productos")
    public List<ProductoVendidoResponse> topProductos(@RequestParam(value = "limite", defaultValue = "5") int limite) {
        return reporteService.topProductos(limite);
    }
}
