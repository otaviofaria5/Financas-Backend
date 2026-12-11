package com.financas.service;

import com.financas.dto.AdminResumoResponse;
import com.financas.model.Role;
import com.financas.model.Usuario;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.DespesaRepository;
import com.financas.repository.PessoaRepository;
import com.financas.repository.UsuarioRepository;
import com.financas.security.UsuarioLogado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final PessoaRepository pessoaRepository;
    private final CategoriaRepository categoriaRepository;
    private final DespesaRepository despesaRepository;

    public AdminService(UsuarioRepository usuarioRepository,
                        PessoaRepository pessoaRepository,
                        CategoriaRepository categoriaRepository,
                        DespesaRepository despesaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pessoaRepository = pessoaRepository;
        this.categoriaRepository = categoriaRepository;
        this.despesaRepository = despesaRepository;
    }

    public AdminResumoResponse resumo() {
        return new AdminResumoResponse(
                usuarioRepository.count(),
                pessoaRepository.count(),
                categoriaRepository.count(),
                despesaRepository.count());
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario alterarRole(Long id, Role novaRole) {
        Usuario adminLogado = UsuarioLogado.get();
        if (adminLogado.getId().equals(id) && novaRole != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Você não pode remover seu próprio perfil ADMIN");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        usuario.setRole(novaRole);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void removerUsuario(Long id) {
        Usuario adminLogado = UsuarioLogado.get();
        if (adminLogado.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Você não pode excluir sua própria conta de admin");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        despesaRepository.deleteByUsuarioId(id);
        pessoaRepository.deleteByUsuarioId(id);
        categoriaRepository.deleteByUsuarioId(id);
        usuarioRepository.delete(usuario);
    }
}
