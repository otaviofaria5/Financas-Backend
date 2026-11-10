package com.financas.dto;

import java.math.BigDecimal;
import java.util.List;

public record BalancoResponse(
        String mesReferencia,
        BigDecimal totalGeral,
        List<SaldoPessoa> saldos) {
}