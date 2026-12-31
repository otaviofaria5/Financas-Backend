package com.financas.controller;

import com.financas.dto.BalancoResponse;
import com.financas.dto.DespesaRequest;
import com.financas.model.Despesa;
import com.financas.service.DespesaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/despesas")
@Tag(name = "Despesas")
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @GetMapping
    public List<Despesa> listar(@RequestParam(required = false) String mes) {
        return despesaService.listar(mes);
    }

    @GetMapping("/compartilhadas")
    public List<Despesa> listarCompartilhadas(@RequestParam(required = false) String mes) {
        return despesaService.listarCompartilhadas(mes);
    }

    @GetMapping("/balanco")
    public BalancoResponse balanco(@RequestParam String mes) {
        return despesaService.calcularBalanco(mes);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Despesa criar(@Valid @RequestBody DespesaRequest request) {
        return despesaService.criar(request);
    }

    @PutMapping("/{id}")
    public Despesa atualizar(@PathVariable Long id, @Valid @RequestBody DespesaRequest request) {
        return despesaService.atualizar(id, request);
    }

    @PatchMapping("/{id}/status")
    public Despesa alterarStatus(@PathVariable Long id, @RequestParam String status) {
        return despesaService.alterarStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        despesaService.remover(id);
    }
}
