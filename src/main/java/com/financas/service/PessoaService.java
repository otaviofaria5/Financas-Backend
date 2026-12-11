package com.financas.service;

import com.financas.model.Pessoa;
import com.financas.model.Usuario;
import com.financas.repository.DespesaRepository;
import com.financas.repository.PessoaRepository;
import com.financas.security.UsuarioLogado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PessoaService {

    private final PessoaRepository pessoaRepository;
    private final DespesaRepository despesaRepository;

    public PessoaService(PessoaRepository pessoaRepository, DespesaRepository despesaRepository) {
        this.pessoaRepository = pessoaRepository;
        this.despesaRepository = despesaRepository;
    }

    public List<Pessoa> listar() {
        Usuario usuario = UsuarioLogado.get();
        return pessoaRepository.findByUsuarioId(usuario.getId());
    }

    public Pessoa criar(Pessoa pessoa) {
        pessoa.setId(null);
        pessoa.setUsuario(UsuarioLogado.get());
        return pessoaRepository.save(pessoa);
    }

    public Pessoa atualizar(Long id, Pessoa dados) {
        Usuario usuario = UsuarioLogado.get();
        Pessoa pessoa = pessoaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        pessoa.setNome(dados.getNome());
        pessoa.setEmail(dados.getEmail());
        return pessoaRepository.save(pessoa);
    }

    public void remover(Long id) {
        Usuario usuario = UsuarioLogado.get();
        Pessoa pessoa = pessoaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        if (despesaRepository.existsByPagadorIdOrParticipanteId(pessoa.getId(), pessoa.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pessoa tem despesas vinculadas");
        }
        pessoaRepository.delete(pessoa);
    }
}
