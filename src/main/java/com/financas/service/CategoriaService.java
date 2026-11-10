package com.financas.service;

import com.financas.model.Categoria;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.DespesaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final DespesaRepository despesaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, DespesaRepository despesaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.despesaRepository = despesaRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria criar(Categoria categoria) {
        if (categoriaRepository.existsByNomeIgnoreCase(categoria.getNome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Essa categoria já existe");
        }
        categoria.setId(null);
        return categoriaRepository.save(categoria);
    }

    public void remover(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada");
        }
        if (despesaRepository.existsByCategoriaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoria tem despesas vinculadas");
        }
        categoriaRepository.deleteById(id);
    }
}