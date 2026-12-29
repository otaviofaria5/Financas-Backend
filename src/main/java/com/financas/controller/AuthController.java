package com.financas.controller;

import com.financas.dto.AuthResponse;
import com.financas.dto.LoginRequest;
import com.financas.dto.PerfilRequest;
import com.financas.dto.RegisterRequest;
import com.financas.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest dados) {
        return authService.register(dados);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest dados) {
        return authService.login(dados);
    }

    @PutMapping("/perfil")
    public AuthResponse atualizarPerfil(@Valid @RequestBody PerfilRequest dados) {
        return authService.atualizarPerfil(dados);
    }
}
