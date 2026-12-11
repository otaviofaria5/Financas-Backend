package com.financas.dto;

public record AdminResumoResponse(
        long totalUsuarios,
        long totalPessoas,
        long totalCategorias,
        long totalDespesas
) {
}
