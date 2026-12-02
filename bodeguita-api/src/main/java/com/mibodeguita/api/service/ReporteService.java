package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.ProductoVendidoResponse;
import com.mibodeguita.api.dto.ResumenResponse;

import java.util.List;

public interface ReporteService {
    ResumenResponse resumenDelDia();
    List<ProductoVendidoResponse> topProductos(int limite);
}
