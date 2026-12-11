package com.financas.service;

import com.financas.model.Categoria;
import com.financas.model.Usuario;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.DespesaRepository;
import com.financas.security.UsuarioLogado;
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
        Usuario usuario = UsuarioLogado.get();
        return categoriaRepository.findByUsuarioId(usuario.getId());
    }

    public Categoria criar(Categoria categoria) {
        Usuario usuario = UsuarioLogado.get();
        if (categoriaRepository.existsByNomeIgnoreCaseAndUsuarioId(categoria.getNome(), usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Essa categoria já existe");
        }
        categoria.setId(null);
        categoria.setUsuario(usuario);
        return categoriaRepository.save(categoria);
    }

    public void remover(Long id) {
        Usuario usuario = UsuarioLogado.get();
        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));
        if (despesaRepository.existsByCategoriaId(categoria.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoria tem despesas vinculadas");
        }
        categoriaRepository.delete(categoria);
    }
}
