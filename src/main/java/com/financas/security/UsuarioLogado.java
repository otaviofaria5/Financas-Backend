package com.financas.security;

import com.financas.model.Usuario;
import org.springframework.security.core.context.SecurityContextHolder;

public class UsuarioLogado {

    public static Usuario get() {
        return (Usuario) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}