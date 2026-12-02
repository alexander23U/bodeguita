package com.mibodeguita.api.service.impl;

import com.mibodeguita.api.dto.CategoriaRequest;
import com.mibodeguita.api.dto.CategoriaResponse;
import com.mibodeguita.api.entity.Categoria;
import com.mibodeguita.api.exception.RecursoNoEncontradoException;
import com.mibodeguita.api.exception.ReglaNegocioException;
import com.mibodeguita.api.repository.CategoriaRepository;
import com.mibodeguita.api.service.CategoriaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream().map(CategoriaResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ReglaNegocioException("Ya existe una categoría con el nombre '" + request.nombre() + "'");
        }
        Categoria categoria = new Categoria(request.nombre().trim(), request.descripcion());
        categoria.setActivo(request.activo() == null || request.activo());
        return CategoriaResponse.desde(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidad(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new ReglaNegocioException("Ya existe otra categoría con el nombre '" + request.nombre() + "'");
        }
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(request.descripcion());
        if (request.activo() != null) categoria.setActivo(request.activo());
        return CategoriaResponse.desde(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);
        long productos = categoriaRepository.contarProductos(id);
        if (productos > 0) {
            throw new ReglaNegocioException("No se puede eliminar la categoría '" + categoria.getNombre()
                    + "' porque tiene " + productos + " producto(s). Desactívela o reasigne sus productos.");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría con id " + id + " no existe"));
    }
}
