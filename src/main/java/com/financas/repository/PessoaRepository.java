package com.financas.repository;

import com.financas.model.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    List<Pessoa> findByUsuarioId(Long usuarioId);
    Optional<Pessoa> findByIdAndUsuarioId(Long id, Long usuarioId);
    void deleteByUsuarioId(Long usuarioId);
}
