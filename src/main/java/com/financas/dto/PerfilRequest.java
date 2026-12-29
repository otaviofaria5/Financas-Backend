package com.financas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record PerfilRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$", message = "Informe um e-mail válido (ex.: nome@email.com)")
        String email,
        String novaSenha,
        @DecimalMin(value = "0.00", message = "O salário não pode ser negativo") BigDecimal salarioMensal,
        @DecimalMin(value = "0.00", message = "O limite não pode ser negativo") BigDecimal limiteMensal
) {
}
