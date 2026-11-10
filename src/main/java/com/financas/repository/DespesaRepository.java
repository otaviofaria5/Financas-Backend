package com.financas.repository;

import com.financas.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {
    List<Despesa> findByMesReferencia(String mesReferencia);
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByPagadorIdOrParticipanteId(Long pagadorId, Long participanteId);
}