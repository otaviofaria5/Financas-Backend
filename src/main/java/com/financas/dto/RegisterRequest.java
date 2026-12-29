package com.financas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$", message = "Informe um e-mail válido (ex.: nome@email.com)")
        String email,
        @NotBlank(message = "A senha é obrigatória") @Size(min = 4, message = "A senha deve ter no mínimo 4 caracteres") String senha
) {
}
