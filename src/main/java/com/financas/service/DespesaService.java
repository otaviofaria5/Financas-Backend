package com.financas.service;

import com.financas.dto.BalancoResponse;
import com.financas.dto.DespesaRequest;
import com.financas.dto.SaldoPessoa;
import com.financas.model.Categoria;
import com.financas.model.Despesa;
import com.financas.model.Pessoa;
import com.financas.model.StatusDespesa;
import com.financas.model.Usuario;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.DespesaRepository;
import com.financas.repository.PessoaRepository;
import com.financas.security.UsuarioLogado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class DespesaService {

    private static final BigDecimal CEM = new BigDecimal("100.00");

    private final DespesaRepository despesaRepository;
    private final CategoriaRepository categoriaRepository;
    private final PessoaRepository pessoaRepository;

    public DespesaService(DespesaRepository despesaRepository,
                          CategoriaRepository categoriaRepository,
                          PessoaRepository pessoaRepository) {
        this.despesaRepository = despesaRepository;
        this.categoriaRepository = categoriaRepository;
        this.pessoaRepository = pessoaRepository;
    }

    public List<Despesa> listar(String mesReferencia) {
        Long usuarioId = UsuarioLogado.get().getId();
        if (mesReferencia == null || mesReferencia.isBlank()) {
            return despesaRepository.findByUsuarioId(usuarioId);
        }
        return despesaRepository.findByMesReferenciaAndUsuarioId(mesReferencia, usuarioId);
    }

    public List<Despesa> listarCompartilhadas(String mesReferencia) {
        Usuario usuario = UsuarioLogado.get();
        String mes = (mesReferencia == null || mesReferencia.isBlank()) ? null : mesReferencia;
        return despesaRepository.buscarCompartilhadasComigo(usuario.getEmail(), usuario.getId(), mes);
    }

    public Despesa alterarStatus(Long id, String status) {
        Usuario usuario = UsuarioLogado.get();
        Despesa despesa = despesaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Despesa não encontrada"));

        boolean ehDono = despesa.getUsuario().getId().equals(usuario.getId());
        boolean ehPagadorPorEmail = despesa.getPagador() != null
                && despesa.getPagador().getEmail() != null
                && despesa.getPagador().getEmail().equalsIgnoreCase(usuario.getEmail());
        boolean ehParticipantePorEmail = despesa.getParticipante() != null
                && despesa.getParticipante().getEmail() != null
                && despesa.getParticipante().getEmail().equalsIgnoreCase(usuario.getEmail());

        if (!ehDono && !ehPagadorPorEmail && !ehParticipantePorEmail) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Despesa não encontrada");
        }

        despesa.setStatus(converterStatus(status));
        return despesaRepository.save(despesa);
    }

    public Despesa criar(DespesaRequest dados) {
        Usuario usuario = UsuarioLogado.get();
        Despesa despesa = new Despesa();
        despesa.setUsuario(usuario);
        preencherDespesa(despesa, dados, usuario.getId());
        return despesaRepository.save(despesa);
    }

    public Despesa atualizar(Long id, DespesaRequest dados) {
        Long usuarioId = UsuarioLogado.get().getId();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Despesa não encontrada"));
        preencherDespesa(despesa, dados, usuarioId);
        return despesaRepository.save(despesa);
    }

    public void remover(Long id) {
        Long usuarioId = UsuarioLogado.get().getId();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Despesa não encontrada"));
        despesaRepository.delete(despesa);
    }

    public BalancoResponse calcularBalanco(String mesReferencia) {
        Long usuarioId = UsuarioLogado.get().getId();
        List<Despesa> despesas = despesaRepository.findByMesReferenciaAndUsuarioId(mesReferencia, usuarioId);
        List<Pessoa> pessoas = pessoaRepository.findByUsuarioId(usuarioId);

        BigDecimal totalGeral = BigDecimal.ZERO;
        for (Despesa despesa : despesas) {
            totalGeral = totalGeral.add(despesa.getValorTotal());
        }

        List<SaldoPessoa> saldos = new ArrayList<>();
        for (Pessoa pessoa : pessoas) {
            BigDecimal totalPago = BigDecimal.ZERO;
            BigDecimal totalDevido = BigDecimal.ZERO;

            for (Despesa despesa : despesas) {
                if (despesa.getPagador().getId().equals(pessoa.getId())) {
                    totalPago = totalPago.add(despesa.getValorTotal());
                    totalDevido = totalDevido.add(despesa.getValorPagador());
                } else if (despesa.getParticipante() != null
                        && despesa.getParticipante().getId().equals(pessoa.getId())) {
                    totalDevido = totalDevido.add(despesa.getValorParticipante());
                }
            }

            BigDecimal saldo = totalPago.subtract(totalDevido);
            saldos.add(new SaldoPessoa(
                    pessoa.getId(),
                    pessoa.getNome(),
                    arredondar(totalPago),
                    arredondar(totalDevido),
                    arredondar(saldo)));
        }

        return new BalancoResponse(mesReferencia, arredondar(totalGeral), saldos);
    }

    private void preencherDespesa(Despesa despesa, DespesaRequest dados, Long usuarioId) {
        if (!dados.mesReferencia().matches("^(0[1-9]|1[0-2])/\\d{4}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use o formato MM/AAAA para o mês");
        }

        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(dados.categoriaId(), usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));

        Pessoa pagador = pessoaRepository.findByIdAndUsuarioId(dados.pagadorId(), usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pagador não encontrado"));

        Pessoa participante = buscarParticipante(dados.pagadorId(), dados.participanteId(), usuarioId);

        despesa.setDescricao(dados.descricao());
        despesa.setCategoria(categoria);
        despesa.setValorTotal(arredondar(dados.valorTotal()));
        despesa.setMesReferencia(dados.mesReferencia());
        despesa.setPagador(pagador);
        despesa.setParticipante(participante);
        despesa.setStatus(converterStatus(dados.status()));

        calcularRateio(despesa, dados);
    }

    private Pessoa buscarParticipante(Long pagadorId, Long participanteId, Long usuarioId) {
        if (participanteId == null) {
            return null;
        }
        if (participanteId.equals(pagadorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagador e participante não podem ser a mesma pessoa");
        }
        return pessoaRepository.findByIdAndUsuarioId(participanteId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Participante não encontrado"));
    }

    private void calcularRateio(Despesa despesa, DespesaRequest dados) {
        BigDecimal valorTotal = despesa.getValorTotal();

        // Despesa individual: 100% para o pagador
        if (despesa.getParticipante() == null) {
            despesa.setPercentualPagador(CEM);
            despesa.setPercentualParticipante(arredondar(BigDecimal.ZERO));
            despesa.setValorPagador(valorTotal);
            despesa.setValorParticipante(arredondar(BigDecimal.ZERO));
            return;
        }

        // Despesa compartilhada: se não informar percentual, divide 50/50
        BigDecimal percPagador = dados.percentualPagador();
        BigDecimal percParticipante = dados.percentualParticipante();

        if (percPagador == null && percParticipante == null) {
            percPagador = new BigDecimal("50.00");
            percParticipante = new BigDecimal("50.00");
        } else if (percPagador == null) {
            percParticipante = arredondar(percParticipante);
            percPagador = CEM.subtract(percParticipante);
        } else if (percParticipante == null) {
            percPagador = arredondar(percPagador);
            percParticipante = CEM.subtract(percPagador);
        } else {
            percPagador = arredondar(percPagador);
            percParticipante = arredondar(percParticipante);
        }

        if (percPagador.compareTo(BigDecimal.ZERO) < 0
                || percParticipante.compareTo(BigDecimal.ZERO) < 0
                || percPagador.add(percParticipante).compareTo(CEM) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Os percentuais precisam somar 100%");
        }

        BigDecimal valorPagador = valorTotal.multiply(percPagador).divide(CEM, 2, RoundingMode.HALF_UP);
        BigDecimal valorParticipante = valorTotal.subtract(valorPagador);

        despesa.setPercentualPagador(percPagador);
        despesa.setPercentualParticipante(percParticipante);
        despesa.setValorPagador(valorPagador);
        despesa.setValorParticipante(arredondar(valorParticipante));
    }

    private StatusDespesa converterStatus(String status) {
        if (status == null || status.isBlank()) {
            return StatusDespesa.PENDENTE;
        }
        try {
            return StatusDespesa.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status inválido. Use PENDENTE ou PAGO");
        }
    }

    private BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
