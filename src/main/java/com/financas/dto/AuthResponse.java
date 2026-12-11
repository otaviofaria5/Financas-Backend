package com.financas.dto;

public record AuthResponse(
        String token,
        String nome,
        String email,
        String role
) {
}
