package com.financas.dto;

import java.math.BigDecimal;

public record SaldoPessoa(
        Long pessoaId,
        String nome,
        BigDecimal totalPago,
        BigDecimal totalDevido,
        BigDecimal saldo 
    ) {
}