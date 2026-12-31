package com.financas.repository;

import com.financas.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {
    List<Despesa> findByUsuarioId(Long usuarioId);
    List<Despesa> findByMesReferenciaAndUsuarioId(String mesReferencia, Long usuarioId);
    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByPagadorIdOrParticipanteId(Long pagadorId, Long participanteId);
    void deleteByUsuarioId(Long usuarioId);

    @Query("""
            SELECT d FROM Despesa d
            LEFT JOIN d.participante p
            WHERE d.usuario.id <> :usuarioId
              AND (LOWER(d.pagador.email) = LOWER(:email) OR LOWER(p.email) = LOWER(:email))
              AND (:mes IS NULL OR :mes = '' OR d.mesReferencia = :mes)
            """)
    List<Despesa> buscarCompartilhadasComigo(@Param("email") String email,
                                             @Param("usuarioId") Long usuarioId,
                                             @Param("mes") String mes);
}
