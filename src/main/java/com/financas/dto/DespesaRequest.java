package com.financas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DespesaRequest(
        @NotBlank String descricao,
        @NotNull Long categoriaId,
        @NotNull @Positive BigDecimal valorTotal,
        @NotBlank String mesReferencia,
        @NotNull Long pagadorId,
        Long participanteId,
        BigDecimal percentualPagador,
        BigDecimal percentualParticipante,
        String status
) {
}