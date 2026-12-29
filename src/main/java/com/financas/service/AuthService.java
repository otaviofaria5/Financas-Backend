package com.financas.service;

import com.financas.dto.AuthResponse;
import com.financas.dto.LoginRequest;
import com.financas.dto.PerfilRequest;
import com.financas.dto.RegisterRequest;
import com.financas.model.Categoria;
import com.financas.model.Pessoa;
import com.financas.model.Role;
import com.financas.model.Usuario;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.PessoaRepository;
import com.financas.repository.UsuarioRepository;
import com.financas.security.JwtService;
import com.financas.security.UsuarioLogado;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AuthService {

    private static final List<String> CATEGORIAS_PADRAO = List.of(
            "Moradia",
            "Alimentação",
            "Contas da Casa",
            "Transporte",
            "Saúde",
            "Lazer",
            "Assinaturas"
    );

    private final UsuarioRepository usuarioRepository;
    private final PessoaRepository pessoaRepository;
    private final CategoriaRepository categoriaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String adminEmail;

    public AuthService(UsuarioRepository usuarioRepository,
                       PessoaRepository pessoaRepository,
                       CategoriaRepository categoriaRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       @Value("${admin.email:}") String adminEmail) {
        this.usuarioRepository = usuarioRepository;
        this.pessoaRepository = pessoaRepository;
        this.categoriaRepository = categoriaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminEmail = adminEmail;
    }

    @Transactional
    public AuthResponse register(RegisterRequest dados) {
        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setSenha(passwordEncoder.encode(dados.senha()));

        if (adminEmail != null && !adminEmail.isBlank() && adminEmail.trim().equalsIgnoreCase(dados.email().trim())) {
            usuario.setRole(Role.ADMIN);
        } else {
            usuario.setRole(Role.USER);
        }

        usuarioRepository.save(usuario);

        Pessoa titular = new Pessoa();
        titular.setNome(usuario.getNome());
        titular.setEmail(usuario.getEmail());
        titular.setUsuario(usuario);
        pessoaRepository.save(titular);

        for (String nomeCategoria : CATEGORIAS_PADRAO) {
            Categoria categoria = new Categoria();
            categoria.setNome(nomeCategoria);
            categoria.setUsuario(usuario);
            categoriaRepository.save(categoria);
        }

        String token = jwtService.gerarToken(usuario.getEmail());
        return montarAuthResponse(token, usuario);
    }

    public AuthResponse login(LoginRequest dados) {
        Usuario usuario = usuarioRepository.findByEmail(dados.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));

        if (!passwordEncoder.matches(dados.senha(), usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
        }

        String token = jwtService.gerarToken(usuario.getEmail());
        return montarAuthResponse(token, usuario);
    }

    @Transactional
    public AuthResponse atualizarPerfil(PerfilRequest dados) {
        Usuario logado = UsuarioLogado.get();
        Usuario usuario = usuarioRepository.findById(logado.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        String novoEmail = dados.email().trim();
        if (!novoEmail.equalsIgnoreCase(usuario.getEmail()) && usuarioRepository.existsByEmail(novoEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        usuario.setNome(dados.nome().trim());
        usuario.setEmail(novoEmail);
        usuario.setSalarioMensal(dados.salarioMensal());
        usuario.setLimiteMensal(dados.limiteMensal());

        if (dados.novaSenha() != null && !dados.novaSenha().isBlank()) {
            if (dados.novaSenha().length() < 4) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter no mínimo 4 caracteres");
            }
            usuario.setSenha(passwordEncoder.encode(dados.novaSenha()));
        }

        usuarioRepository.save(usuario);

        String novoToken = jwtService.gerarToken(usuario.getEmail());
        return montarAuthResponse(novoToken, usuario);
    }

    private AuthResponse montarAuthResponse(String token, Usuario usuario) {
        return new AuthResponse(
                token,
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRole().name(),
                usuario.getSalarioMensal(),
                usuario.getLimiteMensal()
        );
    }
}
