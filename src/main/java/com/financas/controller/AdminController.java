package com.financas.controller;

import com.financas.dto.AdminResumoResponse;
import com.financas.model.Role;
import com.financas.model.Usuario;
import com.financas.service.AdminService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/resumo")
    public AdminResumoResponse resumo() {
        return adminService.resumo();
    }

    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return adminService.listarUsuarios();
    }

    @PatchMapping("/usuarios/{id}/role")
    public Usuario alterarRole(@PathVariable Long id, @RequestParam Role role) {
        return adminService.alterarRole(id, role);
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerUsuario(@PathVariable Long id) {
        adminService.removerUsuario(id);
    }
}
