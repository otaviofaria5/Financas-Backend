package com.financas.service;

import org.springframework.stereotype.Service;
import com.financas.model.Pessoa;
import com.financas.repository.DespesaRepository;
import com.financas.repository.PessoaRepository;
import org.springframework.http.HttpStatus;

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
        return pessoaRepository.findAll();
    }

    public Pessoa criar(Pessoa pessoa) {
        pessoa.setId(null);
        return pessoaRepository.save(pessoa);
    }

    
    public Pessoa atualizar(Long id, Pessoa dados) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        pessoa.setNome(dados.getNome());
        pessoa.setEmail(dados.getEmail());
        return pessoaRepository.save(pessoa);
    }

        public void remover(Long id) {
        if (!pessoaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada");
        }
        if (despesaRepository.existsByPagadorIdOrParticipanteId(id, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pessoa tem despesas vinculadas");
        }
        pessoaRepository.deleteById(id);
    }
}
