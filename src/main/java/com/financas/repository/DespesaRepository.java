package com.financas.repository;

import com.financas.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {
    List<Despesa> findByUsuarioId(Long usuarioId);
    List<Despesa> findByMesReferenciaAndUsuarioId(String mesReferencia, Long usuarioId);
    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByPagadorIdOrParticipanteId(Long pagadorId, Long participanteId);
    void deleteByUsuarioId(Long usuarioId);
}
