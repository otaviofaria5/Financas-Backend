package com.financas.dto;

import java.math.BigDecimal;

public record AuthResponse(
        String token,
        String nome,
        String email,
        String role,
        BigDecimal salarioMensal,
        BigDecimal limiteMensal
) {
}
