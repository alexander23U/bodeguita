package com.mibodeguita.api.service;

import com.mibodeguita.api.dto.CategoriaResponse;
import com.mibodeguita.api.dto.ProductoResponse;
import com.mibodeguita.api.dto.TiendaConfigResponse;

import java.util.List;

/** Catálogo PÚBLICO de la tienda en línea (no requiere iniciar sesión). */
public interface TiendaService {
    List<ProductoResponse> catalogo(String texto, Long categoriaId, boolean soloOfertas, String orden);
    ProductoResponse producto(Long id);
    List<CategoriaResponse> categorias();
    List<ProductoResponse> masVendidos(int limite);
    TiendaConfigResponse configuracion();
}
